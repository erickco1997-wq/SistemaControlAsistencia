package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlumnoDAO {
    Conexion conectar = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public boolean registrar(Alumno al) {
        String sql = "INSERT INTO Alumnos (Nombres, Apellidos, DNI, Email, Telefono, Direccion, Grado, Seccion, HorarioID, Estado) VALUES (?,?,?,?,?,?,?,?,?,1)";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, al.getNombres());
            ps.setString(2, al.getApellidos());
            ps.setString(3, al.getDni());
            ps.setString(4, al.getEmail());
            ps.setString(5, al.getTelefono());
            ps.setString(6, al.getDireccion());
            ps.setString(7, al.getGrado());
            ps.setString(8, al.getSeccion());
            ps.setInt(9, al.getHorarioId());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al registrar alumno: " + e.toString());
            return false;
        }
    }
    public boolean modificar(Alumno al) {
    // Usamos CodigoAlumno en el WHERE porque es inmutable
    String sql = "UPDATE Alumnos SET Nombres=?, Apellidos=?, DNI=?, Email=?, Telefono=?, Direccion=?, Grado=?, Seccion=?, HorarioID=? WHERE CodigoAlumno=?";
    try {
        con = conectar.getConexion();
        ps = con.prepareStatement(sql);
        ps.setString(1, al.getNombres());
        ps.setString(2, al.getApellidos());
        ps.setString(3, al.getDni());
        ps.setString(4, al.getEmail());
        ps.setString(5, al.getTelefono());
        ps.setString(6, al.getDireccion());
        ps.setString(7, al.getGrado());
        ps.setString(8, al.getSeccion());
        ps.setInt(9, al.getHorarioId());
        ps.setString(10, al.getCodigo()); // Identificador único (A00001)
        
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        System.err.println("Error al modificar: " + e.toString());
        return false;
    }
}

    public List<Alumno> listar(String valor) {
        List<Alumno> lista = new ArrayList<>();
        String sql = "SELECT * FROM Alumnos WHERE Estado = 1 AND (DNI LIKE ? OR Apellidos LIKE ?)";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, "%" + valor + "%");
            ps.setString(2, "%" + valor + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                Alumno al = new Alumno();
                al.setCodigo(rs.getString("CodigoAlumno"));
                al.setNombres(rs.getString("Nombres"));
                al.setApellidos(rs.getString("Apellidos"));
                al.setDni(rs.getString("DNI"));
                al.setGrado(rs.getString("Grado"));
                al.setSeccion(rs.getString("Seccion"));
                al.setTelefono(rs.getString("Telefono"));
                lista.add(al);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar alumnos: " + e.toString());
        }
        return lista;
    }

    public Alumno buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM Alumnos WHERE CodigoAlumno = ? AND Estado = 1";
        Alumno alu = null;
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();
            if (rs.next()) {
                alu = new Alumno();
                alu.setCodigo(rs.getString("CodigoAlumno"));
                alu.setNombres(rs.getString("Nombres"));
                alu.setApellidos(rs.getString("Apellidos"));
                alu.setDni(rs.getString("DNI"));
                alu.setTelefono(rs.getString("Telefono"));
                alu.setDireccion(rs.getString("Direccion"));
                alu.setEmail(rs.getString("Email"));
                alu.setGrado(rs.getString("Grado"));
                alu.setSeccion(rs.getString("Seccion"));
                alu.setHorarioId(rs.getInt("HorarioID"));
            }
        } catch (SQLException e) {
            System.err.println("Error buscar alumno: " + e.toString());
        }
        return alu;
    }
    
}