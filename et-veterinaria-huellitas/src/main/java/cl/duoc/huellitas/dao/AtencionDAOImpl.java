package cl.duoc.huellitas.dao;

import cl.duoc.huellitas.conexion.ConexionDB;
import cl.duoc.huellitas.model.AtencionVeterinaria;
import cl.duoc.huellitas.model.ConsultaGeneral;
import cl.duoc.huellitas.model.DatoInvalidoException;
import cl.duoc.huellitas.model.Mascota;
import cl.duoc.huellitas.model.Vacunacion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class AtencionDAOImpl implements IAtencionDAO {

    @Override
    public ArrayList<AtencionVeterinaria> obtenerTodos() throws PersistenciaException {
        ArrayList<AtencionVeterinaria> lista = new ArrayList<>();
        String sql = "SELECT a.*, m.nombre, m.especie, m.edad, m.nombre_responsable, m.telefono " +
                "FROM atencion_veterinaria a " +
                "INNER JOIN mascota m ON a.codigo_mascota = m.codigo_mascota";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Mascota m = new Mascota(
                        rs.getString("codigo_mascota"),
                        rs.getString("nombre"),
                        rs.getString("especie"),
                        rs.getInt("edad"),
                        rs.getString("nombre_responsable"),
                        rs.getString("telefono")
                );

                String tipo = rs.getString("tipo_atencion");

                if ("CONSULTA".equalsIgnoreCase(tipo)) {
                    ConsultaGeneral c = new ConsultaGeneral(
                            rs.getString("codigo_atencion"),
                            rs.getString("fecha_hora"),
                            rs.getString("profesional"),
                            rs.getString("estado"),
                            m,
                            rs.getString("motivo_consulta"),
                            rs.getInt("duracion_minutos")
                    );
                    lista.add(c);
                } else if ("VACUNACION".equalsIgnoreCase(tipo)) {
                    Vacunacion v = new Vacunacion(
                            rs.getString("codigo_atencion"),
                            rs.getString("fecha_hora"),
                            rs.getString("profesional"),
                            rs.getString("estado"),
                            m,
                            rs.getString("nombre_vacuna"),
                            rs.getDouble("dosis_ml")
                    );
                    lista.add(v);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener atenciones: " + e.getMessage(), e);
        } catch (DatoInvalidoException e) {
            throw new PersistenciaException("Datos inválidos en atenciones: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void insertar(AtencionVeterinaria a) throws PersistenciaException {
        String sql = "INSERT INTO atencion_veterinaria VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, a.getCodigoAtencion());
            ps.setString(2, a.getFechaHora());
            ps.setString(3, a.getProfesional());
            ps.setString(4, a.getEstado());
            ps.setString(5, a.getTipoAtencion());
            ps.setString(6, a.getMascota().getCodigoMascota());

            if (a instanceof ConsultaGeneral) {
                ConsultaGeneral c = (ConsultaGeneral) a;
                ps.setString(7, c.getMotivoConsulta());
                ps.setInt(8, c.getDuracionMinutos());
                ps.setObject(9, null);
                ps.setObject(10, null);
            } else if (a instanceof Vacunacion) {
                Vacunacion v = (Vacunacion) a;
                ps.setObject(7, null);
                ps.setObject(8, null);
                ps.setString(9, v.getNombreVacuna());
                ps.setDouble(10, v.getDosisMl());
            }

            ps.setDouble(11, a.calcularCosto());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo insertar la atención.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar la atención: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(String codigoAtencion, String nuevoEstado) throws PersistenciaException {
        String sql = "UPDATE atencion_veterinaria SET estado = ? WHERE codigo_atencion = ?";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setString(2, codigoAtencion);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la atención para actualizar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la atención: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigoAtencion) throws PersistenciaException {
        String sql = "DELETE FROM atencion_veterinaria WHERE codigo_atencion = ?";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigoAtencion);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la atención para eliminar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la atención: " + e.getMessage(), e);
        }
    }
}