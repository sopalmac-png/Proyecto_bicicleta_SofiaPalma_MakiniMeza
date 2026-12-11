package cl.duoc.ruedalibre.dao;

import cl.duoc.ruedalibre.conexion.ConexionBD;
import cl.duoc.ruedalibre.model.Bicicleta;
import cl.duoc.ruedalibre.model.BicicletaMontana;
import cl.duoc.ruedalibre.model.BicicletaRuta;
import cl.duoc.ruedalibre.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BicicletaDAOImpl implements BicicletaDAO {

    private static final int ID_TIPO_MONTANA = 1;
    private static final int ID_TIPO_RUTA = 2;

    @Override
    public List<Bicicleta> obtenerTodos() throws PersistenciaException {
        List<Bicicleta> lista = new ArrayList<>();
        String sql = "SELECT b.codigo, b.id_tipo, b.marca, b.modelo, b.anio, b.talla, b.precio_lista, b.estado, " +
                     "b.tipo_suspension, b.rodado, b.velocidades, b.material_cuadro, " +
                     "c.id_cliente, c.nombre_completo, c.telefono, c.correo " +
                     "FROM bicicleta b INNER JOIN cliente c ON b.id_cliente = c.id_cliente ORDER BY b.codigo";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                );

                int idTipo = rs.getInt("id_tipo");
                String codigo = rs.getString("codigo");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                int anio = rs.getInt("anio");
                String talla = rs.getString("talla");
                int precioLista = rs.getInt("precio_lista");
                String estado = rs.getString("estado");

                Bicicleta bici;
                if (idTipo == ID_TIPO_MONTANA) {
                    bici = new BicicletaMontana(
                            codigo, marca, modelo, anio, talla, precioLista, estado, cliente,
                            rs.getString("tipo_suspension"), rs.getDouble("rodado")
                    );
                } else if (idTipo == ID_TIPO_RUTA) {
                    bici = new BicicletaRuta(
                            codigo, marca, modelo, anio, talla, precioLista, estado, cliente,
                            rs.getInt("velocidades"), rs.getString("material_cuadro")
                    );
                } else {
                    throw new PersistenciaException("Tipo de bicicleta desconocido: " + idTipo);
                }

                lista.add(bici);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar bicicletas: " + e.getMessage(), e);
        }

        return lista;
    }

    @Override
    public List<Cliente> obtenerClientes() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id_cliente, nombre_completo, telefono, correo FROM cliente ORDER BY nombre_completo";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("correo")
                ));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar clientes: " + e.getMessage(), e);
        }

        return clientes;
    }

    @Override
    public void insertar(Bicicleta bicicleta) throws PersistenciaException {
        String sql = "INSERT INTO bicicleta (codigo, id_tipo, id_cliente, marca, modelo, anio, talla, " +
                     "precio_lista, estado, tipo_suspension, rodado, velocidades, material_cuadro) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conn = ConexionBD.getConnection()) {
            guardarOActualizarCliente(conn, bicicleta.getCliente());

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, bicicleta.getCodigo());
                ps.setInt(2, obtenerIdTipo(bicicleta));
                ps.setInt(3, bicicleta.getCliente().getId());
                ps.setString(4, bicicleta.getMarca());
                ps.setString(5, bicicleta.getModelo());
                ps.setInt(6, bicicleta.getAnio());
                ps.setString(7, bicicleta.getTalla());
                ps.setInt(8, bicicleta.getPrecioLista());
                ps.setString(9, bicicleta.getEstado());

                if (bicicleta instanceof BicicletaMontana) {
                    BicicletaMontana bm = (BicicletaMontana) bicicleta;
                    ps.setString(10, bm.getTipoSuspension());
                    ps.setDouble(11, bm.getRodado());
                    ps.setObject(12, null);
                    ps.setObject(13, null);
                } else {
                    BicicletaRuta br = (BicicletaRuta) bicicleta;
                    ps.setObject(10, null);
                    ps.setObject(11, null);
                    ps.setInt(12, br.getVelocidades());
                    ps.setString(13, br.getMaterialCuadro());
                }

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo registrar la bicicleta.");
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("El codigo " + bicicleta.getCodigo() + " ya existe.");
            }
            throw new PersistenciaException("Error al guardar bicicleta: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Bicicleta bicicleta) throws PersistenciaException {
        String sql = "UPDATE bicicleta SET id_cliente = ?, marca = ?, modelo = ?, anio = ?, talla = ?, " +
                     "precio_lista = ?, estado = ?, tipo_suspension = ?, rodado = ?, " +
                     "velocidades = ?, material_cuadro = ? WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection()) {
            guardarOActualizarCliente(conn, bicicleta.getCliente());

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, bicicleta.getCliente().getId());
                ps.setString(2, bicicleta.getMarca());
                ps.setString(3, bicicleta.getModelo());
                ps.setInt(4, bicicleta.getAnio());
                ps.setString(5, bicicleta.getTalla());
                ps.setInt(6, bicicleta.getPrecioLista());
                ps.setString(7, bicicleta.getEstado());

                if (bicicleta instanceof BicicletaMontana) {
                    BicicletaMontana bm = (BicicletaMontana) bicicleta;
                    ps.setString(8, bm.getTipoSuspension());
                    ps.setDouble(9, bm.getRodado());
                    ps.setObject(10, null);
                    ps.setObject(11, null);
                } else {
                    BicicletaRuta br = (BicicletaRuta) bicicleta;
                    ps.setObject(8, null);
                    ps.setObject(9, null);
                    ps.setInt(10, br.getVelocidades());
                    ps.setString(11, br.getMaterialCuadro());
                }

                ps.setString(12, bicicleta.getCodigo());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se encontro la bicicleta para actualizar.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar bicicleta: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM bicicleta WHERE codigo = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontro la bicicleta para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar bicicleta: " + e.getMessage(), e);
        }
    }

    private int obtenerIdTipo(Bicicleta bicicleta) throws PersistenciaException {
        if (bicicleta instanceof BicicletaMontana) {
            return ID_TIPO_MONTANA;
        }
        if (bicicleta instanceof BicicletaRuta) {
            return ID_TIPO_RUTA;
        }
        throw new PersistenciaException("Tipo de bicicleta no valido.");
    }

    private void guardarOActualizarCliente(Connection conn, Cliente cliente) throws SQLException {
        if (cliente.getId() > 0 && existeCliente(conn, cliente.getId())) {
            actualizarCliente(conn, cliente);
        } else {
            insertarCliente(conn, cliente);
        }
    }

    private boolean existeCliente(Connection conn, int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cliente WHERE id_cliente = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void insertarCliente(Connection conn, Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (nombre_completo, telefono, correo) VALUES (?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cliente.setId(keys.getInt(1));
                }
            }
        }
    }

    private void actualizarCliente(Connection conn, Cliente cliente) throws SQLException {
        String sql = "UPDATE cliente SET nombre_completo = ?, telefono = ?, correo = ? WHERE id_cliente = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setInt(4, cliente.getId());
            ps.executeUpdate();
        }
    }
}
