/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    // Configuración de la cadena de conexión
    private final String bd = "ControlAsistenciaQR";
    private final String url = "jdbc:sqlserver://DESKTOP-K06OSN1\\SQLEXPRESS:1433;databaseName=" + bd + ";encrypt=true;trustServerCertificate=true;";
    private final String user = "usuario123"; // Cambia esto
    private final String pass = "123"; // Cambia esto
    
    public Connection getConexion() {
        Connection con = null;
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            con = DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Error de conexión: " + e.getMessage());
        }
        return con;
    }
}
