package cl.duoc.huellitas.repository;

import cl.duoc.huellitas.dao.IMascotaDAO;
import cl.duoc.huellitas.dao.MascotaDAOImpl;
import cl.duoc.huellitas.dao.PersistenciaException;
import cl.duoc.huellitas.model.DatoInvalidoException;
import cl.duoc.huellitas.model.Mascota;
import java.util.ArrayList;

public class MascotaRepository {

    private IMascotaDAO mascotaDAO = new MascotaDAOImpl();

    public ArrayList<Mascota> listarMascotas() throws PersistenciaException {
        return mascotaDAO.obtenerTodos();
    }

    public Mascota buscarMascota(String codigo) throws PersistenciaException {
        return mascotaDAO.buscarPorCodigo(codigo);
    }

    public void registrarMascota(Mascota m) throws DatoInvalidoException, PersistenciaException {
        if (mascotaDAO.buscarPorCodigo(m.getCodigoMascota()) != null) {
            throw new DatoInvalidoException("Ya existe una mascota con el código " + m.getCodigoMascota());
        }
        mascotaDAO.insertar(m);
    }

    public void actualizarMascota(Mascota m) throws PersistenciaException {
        mascotaDAO.actualizar(m);
    }

    public void eliminarMascota(String codigo) throws PersistenciaException {
        mascotaDAO.eliminar(codigo);
    }
}