package cl.duoc.ruedalibre.repository;

import cl.duoc.ruedalibre.dao.BicicletaDAO;
import cl.duoc.ruedalibre.dao.PersistenciaException;
import cl.duoc.ruedalibre.model.Bicicleta;
import cl.duoc.ruedalibre.model.Cliente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class BicicletaRepository {

    private final BicicletaDAO dao;
    private final ObservableList<Bicicleta> bicicletas;
    private final ObservableList<Cliente> clientes;

    public BicicletaRepository(BicicletaDAO dao) {
        this.dao = dao;
        this.bicicletas = FXCollections.observableArrayList();
        this.clientes = FXCollections.observableArrayList();
    }

    public ObservableList<Bicicleta> getBicicletas() {
        return bicicletas;
    }

    public ObservableList<Cliente> getClientes() {
        return clientes;
    }

    public void recargar() throws PersistenciaException {
        clientes.setAll(dao.obtenerClientes());
        bicicletas.setAll(dao.obtenerTodos());
    }

    public void registrar(Bicicleta nueva) throws PersistenciaException {
        for (Bicicleta b : bicicletas) {
            if (b.getCodigo().equalsIgnoreCase(nueva.getCodigo())) {
                throw new IllegalArgumentException("El codigo " + nueva.getCodigo() + " ya esta registrado.");
            }
        }
        validarLimiteCliente(nueva, true);
        dao.insertar(nueva);
        recargar();
    }

    public void actualizar(Bicicleta editada) throws PersistenciaException {
        validarLimiteCliente(editada, false);
        dao.actualizar(editada);
        recargar();
    }

    public void eliminar(String codigo) throws PersistenciaException {
        dao.eliminar(codigo);
        recargar();
    }

    // Sobrecarga para eliminar pasando el objeto directamente
    public void eliminar(Bicicleta bicicleta) throws PersistenciaException {
        eliminar(bicicleta.getCodigo());
    }

    // Regla R2: maximo 3 bicicletas por cliente
    private void validarLimiteCliente(Bicicleta bici, boolean esNueva) {
        if (bici.getCliente().getId() == 0) {
            return;
        }
        int contador = 0;
        for (Bicicleta b : bicicletas) {
            if (b.getCliente().getId() == bici.getCliente().getId()) {
                if (esNueva || !b.getCodigo().equalsIgnoreCase(bici.getCodigo())) {
                    contador++;
                }
            }
        }
        if (contador >= 3) {
            throw new IllegalArgumentException("Regla R2: El cliente " + bici.getCliente().getNombreCompleto()
                    + " ya tiene el maximo de 3 bicicletas asociadas.");
        }
    }
}
