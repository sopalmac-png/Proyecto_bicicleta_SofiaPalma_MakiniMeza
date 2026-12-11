package cl.duoc.ruedalibre.dao;

import cl.duoc.ruedalibre.model.Bicicleta;
import cl.duoc.ruedalibre.model.Cliente;
import java.util.List;

public interface BicicletaDAO {

    List<Bicicleta> obtenerTodos() throws PersistenciaException;

    List<Cliente> obtenerClientes() throws PersistenciaException;

    void insertar(Bicicleta bicicleta) throws PersistenciaException;

    void actualizar(Bicicleta bicicleta) throws PersistenciaException;

    void eliminar(String codigo) throws PersistenciaException;
}
