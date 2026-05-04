package p_integrador.conexion;

import java.sql.*;

public class ConexionDB {
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String USER = "PI20261";
    private static final String PASS = "PI20261";

    public static Connection conectar() throws SQLException {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver Oracle no encontrado: " + e.getMessage());
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}