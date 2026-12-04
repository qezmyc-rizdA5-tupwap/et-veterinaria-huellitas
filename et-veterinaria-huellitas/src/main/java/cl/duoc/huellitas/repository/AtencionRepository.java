package cl.duoc.huellitas.repository;

import cl.duoc.huellitas.dao.AtencionDAOImpl;
import cl.duoc.huellitas.dao.IAtencionDAO;
import cl.duoc.huellitas.dao.PersistenciaException;
import cl.duoc.huellitas.model.AtencionVeterinaria;
import cl.duoc.huellitas.model.DatoInvalidoException;
import java.util.ArrayList;

public class AtencionRepository {

    private IAtencionDAO atencionDAO = new AtencionDAOImpl();

    public ArrayList<AtencionVeterinaria> listarAtenciones() throws PersistenciaException {
        return atencionDAO.obtenerTodos();
    }

    public void registrarAtencion(AtencionVeterinaria a) throws DatoInvalidoException, PersistenciaException {
        for (AtencionVeterinaria existente : atencionDAO.obtenerTodos()) {
            if (existente.getCodigoAtencion().equalsIgnoreCase(a.getCodigoAtencion())) {
                throw new DatoInvalidoException("Ya existe una atención con el código " + a.getCodigoAtencion());
            }
        }
        atencionDAO.insertar(a);
    }

    public void actualizarEstadoAtencion(String codigoAtencion, String nuevoEstado) throws PersistenciaException {
        atencionDAO.actualizar(codigoAtencion, nuevoEstado);
    }

    public void eliminarAtencion(String codigoAtencion) throws PersistenciaException {
        atencionDAO.eliminar(codigoAtencion);
    }
}