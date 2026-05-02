package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    Conexion conectar = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM Usuarios WHERE Estado = 1";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Usuario u = new Usuario();
                u.setUsuarioID(rs.getInt("UsuarioID"));
                u.setCodigoUsuario(rs.getString("CodigoUsuario"));
                u.setNombreUsuario(rs.getString("NombreUsuario"));
                u.setNombres(rs.getString("Nombres"));
                u.setApellidos(rs.getString("Apellidos"));
                u.setRol(rs.getString("Rol"));
                u.setEstado(rs.getInt("Estado"));
                // Otros campos si los necesitas mostrar
                lista.add(u);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar: " + e.toString());
        }
        return lista;
    }

    public boolean registrar(Usuario u) {
        String sql = "INSERT INTO Usuarios (NombreUsuario, Contrasena, Nombres, Apellidos, Direccion, Telefono, Email, DNI, Rol, Estado) VALUES (?,?,?,?,?,?,?,?,?,1)";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, u.getNombreUsuario());
            ps.setString(2, u.getContrasena());
            ps.setString(3, u.getNombres());
            ps.setString(4, u.getApellidos());
            ps.setString(5, u.getDireccion());
            ps.setString(6, u.getTelefono());
            ps.setString(7, u.getEmail());
            ps.setString(8, u.getDni());
            ps.setString(9, u.getRol());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar: " + e.toString());
            return false;
        }
    }

    public Usuario login(String nombreUser, String pass) {
        Usuario u = null;
        String sql = "SELECT * FROM Usuarios WHERE NombreUsuario = ? AND Contrasena = ? AND Estado = 1";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, nombreUser);
            ps.setString(2, pass);
            rs = ps.executeQuery();
            if (rs.next()) {
                u = new Usuario();
                u.setUsuarioID(rs.getInt("UsuarioID"));
                u.setNombreUsuario(rs.getString("NombreUsuario"));
                u.setRol(rs.getString("Rol"));
                u.setNombres(rs.getString("Nombres"));
            }
        } catch (SQLException e) {
            System.err.println("Error en login: " + e.toString());
        }
        return u;
    }
}