package cl.duoc.huellitas.dao;

import cl.duoc.huellitas.conexion.ConexionDB;
import cl.duoc.huellitas.model.DatoInvalidoException;
import cl.duoc.huellitas.model.Mascota;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class MascotaDAOImpl implements IMascotaDAO {

    @Override
    public ArrayList<Mascota> obtenerTodos() throws PersistenciaException {
        ArrayList<Mascota> lista = new ArrayList<>();
        String sql = "SELECT * FROM mascota";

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
                lista.add(m);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener mascotas: " + e.getMessage(), e);
        } catch (DatoInvalidoException e) {
            throw new PersistenciaException("Datos inválidos en la base de datos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public Mascota buscarPorCodigo(String codigo) throws PersistenciaException {
        String sql = "SELECT * FROM mascota WHERE codigo_mascota = ?";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Mascota(
                        rs.getString("codigo_mascota"),
                        rs.getString("nombre"),
                        rs.getString("especie"),
                        rs.getInt("edad"),
                        rs.getString("nombre_responsable"),
                        rs.getString("telefono")
                );
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar mascota: " + e.getMessage(), e);
        } catch (DatoInvalidoException e) {
            throw new PersistenciaException("Dato inválido al leer mascota: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void insertar(Mascota m) throws PersistenciaException {
        String sql = "INSERT INTO mascota VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getCodigoMascota());
            ps.setString(2, m.getNombre());
            ps.setString(3, m.getEspecie());
            ps.setInt(4, m.getEdad());
            ps.setString(5, m.getNombreResponsable());
            ps.setString(6, m.getTelefono());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo insertar la mascota.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo insertar la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Mascota m) throws PersistenciaException {
        String sql = "UPDATE mascota SET nombre=?, especie=?, edad=?, nombre_responsable=?, telefono=? WHERE codigo_mascota=?";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getNombre());
            ps.setString(2, m.getEspecie());
            ps.setInt(3, m.getEdad());
            ps.setString(4, m.getNombreResponsable());
            ps.setString(5, m.getTelefono());
            ps.setString(6, m.getCodigoMascota());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la mascota para actualizar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar la mascota: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM mascota WHERE codigo_mascota = ?";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la mascota para eliminar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se puede eliminar la mascota (puede tener atenciones asociadas).", e);
        }
    }
}