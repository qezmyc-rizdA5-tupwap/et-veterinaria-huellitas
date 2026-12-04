package cl.duoc.huellitas.dao;

import cl.duoc.huellitas.model.Mascota;
import java.util.ArrayList;

public interface IMascotaDAO {
    ArrayList<Mascota> obtenerTodos() throws PersistenciaException;

    Mascota buscarPorCodigo(String codigo) throws PersistenciaException;

    void insertar(Mascota mascota) throws PersistenciaException;
    void actualizar(Mascota mascota) throws PersistenciaException;
    void eliminar(String codigoMascota) throws PersistenciaException;
}