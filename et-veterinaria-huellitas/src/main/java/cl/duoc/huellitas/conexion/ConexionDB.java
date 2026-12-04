package cl.duoc.huellitas.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL = "jdbc:mysql://localhost:3306/huellitas_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private ConexionDB (){
    }

    public static Connection getConnection() throws SQLException{
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        try (Connection con = ConexionDB.getConnection()) {
            System.out.println("Conexión exitosa.");
        } catch (SQLException e) {
            System.out.println("No fue posible conectarse: " + e.getMessage());
        }
    }
}

