package Modelo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class HorarioDAO {
    Conexion conectar = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    public boolean registrar(Horario h) {
    // Eliminamos CodigoHorario de la lista de campos y del VALUES (?)
    String sql = "INSERT INTO Horarios (HoraEntrada, HoraSalida, Nivel, Grado, Seccion, Estado) " +
                 "VALUES (?, ?, ?, ?, ?, 1)"; 
    try {
        con = conectar.getConexion();
        ps = con.prepareStatement(sql);
        ps.setTime(1, h.getHoraEntrada());
        ps.setTime(2, h.getHoraSalida());
        ps.setString(3, h.getNivel());
        ps.setString(4, h.getGrado());
        ps.setString(5, h.getSeccion());
        
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        System.out.println("Error al registrar horario: " + e);
        return false;
    }
}

    public List<Horario> listar() {
        List<Horario> lista = new ArrayList<>();
        String sql = "SELECT * FROM Horarios WHERE Estado = 1";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Horario h = new Horario();
                h.setId(rs.getInt("HorarioID"));
                h.setCodigo(rs.getString("CodigoHorario"));
                h.setHoraEntrada(rs.getTime("HoraEntrada"));
                h.setHoraSalida(rs.getTime("HoraSalida"));
                h.setNivel(rs.getString("Nivel"));
                h.setGrado(rs.getString("Grado"));
                h.setSeccion(rs.getString("Seccion"));
                lista.add(h);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar: " + e.toString());
        }
        return lista;
    }
}