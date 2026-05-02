package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DocenteDAO {
    Conexion conectar = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public boolean registrar(Docente doc) {
        // Agregamos Especialidad a la consulta
        String sql = "INSERT INTO Docentes (Nombres, Apellidos, DNI, Email, Telefono, Direccion, Especialidad, HorarioID, Estado) VALUES (?,?,?,?,?,?,?,?,1)";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, doc.getNombres());
            ps.setString(2, doc.getApellidos());
            ps.setString(3, doc.getDni());
            ps.setString(4, doc.getEmail());
            ps.setString(5, doc.getTelefono());
            ps.setString(6, doc.getDireccion());
            ps.setString(7, doc.getEspecialidad()); // <-- Nuevo parámetro
            ps.setInt(8, doc.getHorarioId());
            ps.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al registrar docente: " + e.toString());
            return false;
        }
    }

    public List<Docente> listar(String valor) {
        List<Docente> lista = new ArrayList<>();
        // d.* traerá la nueva columna automáticamente
        String sql = "SELECT d.*, (CAST(h.HoraEntrada AS VARCHAR(5)) + ' - ' + CAST(h.HoraSalida AS VARCHAR(5))) AS HorarioTexto " +
                     "FROM Docentes d INNER JOIN Horarios h ON d.HorarioID = h.HorarioID " +
                     "WHERE d.Estado = 1 AND (d.DNI LIKE ? OR d.Apellidos LIKE ?)";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, "%" + valor + "%");
            ps.setString(2, "%" + valor + "%");
            rs = ps.executeQuery();
            while (rs.next()) {
                Docente doc = new Docente();
                doc.setCodigo(rs.getString("CodigoDocente"));
                doc.setNombres(rs.getString("Nombres"));
                doc.setApellidos(rs.getString("Apellidos"));
                doc.setDni(rs.getString("DNI"));
                doc.setTelefono(rs.getString("Telefono"));
                doc.setEspecialidad(rs.getString("Especialidad")); // <-- Mapeo
                doc.setNombreHorario(rs.getString("HorarioTexto"));
                lista.add(doc);
            }
        } catch (SQLException e) { System.err.println("Error listar: " + e.getMessage()); }
        return lista;
    }
    public Docente buscarPorCodigo(String codigo) {
        String sql = "SELECT * FROM Docentes WHERE CodigoDocente = ? AND Estado = 1";
        Docente doc = null;
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();
            if (rs.next()) {
                doc = new Docente();
                // ... (setters anteriores)
                doc.setEspecialidad(rs.getString("Especialidad")); // <-- Mapeo
                doc.setHorarioId(rs.getInt("HorarioID"));
            }
        } catch (SQLException e) { System.err.println("Error buscar: " + e.toString()); }
        return doc;
    }
}