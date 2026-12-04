package cl.duoc.huellitas.dao;

import cl.duoc.huellitas.model.AtencionVeterinaria;
import java.util.ArrayList;

public interface IAtencionDAO {
    ArrayList<AtencionVeterinaria> obtenerTodos() throws PersistenciaException;
    void insertar(AtencionVeterinaria atencion) throws PersistenciaException;
    void actualizar(String codigoAtencion, String nuevoEstado) throws PersistenciaException;
    void eliminar(String codigoAtencion) throws PersistenciaException;
}
