package Modelo;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class DashboardDAO {
    Conexion conectar = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;
    
   // 1. Total Asistencias Hoy
    public int getTotalAsistenciasHoy() {
        int total = 0;
        String sql = "SELECT COUNT(*) FROM (SELECT AsistenciaAluID FROM AsistenciaAlumnos WHERE Fecha = CAST(GETDATE() AS DATE) " +
                     "UNION ALL SELECT AsistenciaDocID FROM AsistenciaDocentes WHERE Fecha = CAST(GETDATE() AS DATE)) as Todo";
        try {
            con = conectar.getConexion(); // Cambio solicitado: getConexion
            if (con != null) {
                ps = con.prepareStatement(sql);
                rs = ps.executeQuery();
                if (rs.next()) total = rs.getInt(1);
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return total;
    }

    // 2. Top 5 Tardanzas (Alumnos)
    public Map<String, Integer> getTopTardanzas() {
        Map<String, Integer> lista = new HashMap<>();
        String sql = "SELECT TOP 5 (A.Nombres + ' ' + A.Apellidos) as Persona, SUM(AST.MinutosTardanza) as Minutos " +
                     "FROM Alumnos A INNER JOIN AsistenciaAlumnos AST ON A.AlumnoID = AST.AlumnoID " +
                     "GROUP BY A.Nombres, A.Apellidos ORDER BY Minutos DESC";
        try {
            con = conectar.getConexion();
            if (con != null) {
                ps = con.prepareStatement(sql);
                rs = ps.executeQuery();
                while (rs.next()) { lista.put(rs.getString("Persona"), rs.getInt("Minutos")); }
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return lista;
    }

    // 3. Asistencia por Grado
    public Map<String, Integer> getAsistenciaPorGrado() {
        Map<String, Integer> lista = new HashMap<>();
        String sql = "SELECT A.Grado, COUNT(AST.AsistenciaAluID) as Cantidad FROM Alumnos A " +
                     "INNER JOIN AsistenciaAlumnos AST ON A.AlumnoID = AST.AlumnoID " +
                     "WHERE AST.Fecha = CAST(GETDATE() AS DATE) GROUP BY A.Grado";
        try {
            con = conectar.getConexion();
            if (con != null) {
                ps = con.prepareStatement(sql);
                rs = ps.executeQuery();
                while (rs.next()) { lista.put(rs.getString("Grado"), rs.getInt("Cantidad")); }
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return lista;
    }

    // 4. Horas Pico (Línea de tiempo)
    public Map<Integer, Integer> getHorasPico() {
        Map<Integer, Integer> lista = new HashMap<>();
        String sql = "SELECT DATEPART(HOUR, HoraIngreso) as Hora, COUNT(*) as Conteo FROM (" +
                     "SELECT HoraIngreso FROM AsistenciaAlumnos WHERE Fecha = CAST(GETDATE() AS DATE) " +
                     "UNION ALL SELECT HoraIngreso FROM AsistenciaDocentes WHERE Fecha = CAST(GETDATE() AS DATE)) as T " +
                     "WHERE HoraIngreso IS NOT NULL GROUP BY DATEPART(HOUR, HoraIngreso)";
        try {
            con = conectar.getConexion();
            if (con != null) {
                ps = con.prepareStatement(sql);
                rs = ps.executeQuery();
                while (rs.next()) { lista.put(rs.getInt("Hora"), rs.getInt("Conteo")); }
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return lista;
    }

    // 5. Comparativa Alumnos vs Docentes
    public Map<String, Integer> getComparativaRoles() {
        Map<String, Integer> lista = new HashMap<>();
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement("SELECT COUNT(*) FROM AsistenciaAlumnos WHERE Fecha = CAST(GETDATE() AS DATE)");
            rs = ps.executeQuery();
            if (rs.next()) lista.put("Alumnos", rs.getInt(1));
            ps = con.prepareStatement("SELECT COUNT(*) FROM AsistenciaDocentes WHERE Fecha = CAST(GETDATE() AS DATE)");
            rs = ps.executeQuery();
            if (rs.next()) lista.put("Docentes", rs.getInt(1));
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return lista;
    }

    // 6. Estados (Puntual/Tarde)
    public Map<String, Integer> getEstadosAsistencia() {
        Map<String, Integer> lista = new HashMap<>();
        String sql = "SELECT EstadoAsistencia, COUNT(*) FROM (SELECT EstadoAsistencia FROM AsistenciaAlumnos WHERE Fecha = CAST(GETDATE() AS DATE) " +
                     "UNION ALL SELECT EstadoAsistencia FROM AsistenciaDocentes WHERE Fecha = CAST(GETDATE() AS DATE)) as T GROUP BY EstadoAsistencia";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) { lista.put(rs.getString(1), rs.getInt(2)); }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return lista;
    }
    
    // Agrega este método a tu DashboardDAO
public Map<String, Integer> obtenerAlumnosPorSeccion() {
    Map<String, Integer> datos = new HashMap<>();
    String sql = "SELECT Seccion, COUNT(*) as Total FROM Alumnos GROUP BY Seccion";
    try {
        con = conectar.getConexion();
        ps = con.prepareStatement(sql);
        rs = ps.executeQuery();
        while (rs.next()) {
            datos.put("Sección " + rs.getString("Seccion"), rs.getInt("Total"));
        }
    } catch (SQLException e) { System.out.println(e.toString()); }
    return datos;
}

    // 1. Datos para gráfico de barras: Alumnos por Grado
    public Map<String, Integer> obtenerAlumnosPorGrado() {
        Map<String, Integer> datos = new HashMap<>();
        String sql = "SELECT Grado, COUNT(*) as Total FROM Alumnos GROUP BY Grado";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                datos.put(rs.getString("Grado"), rs.getInt("Total"));
            }
        } catch (SQLException e) { System.out.println(e.toString()); }
        return datos;
    }

    // 2. Datos para gráfico de pastel: Alumnos vs Docentes
    public Map<String, Integer> obtenerRatioComunidad() {
        Map<String, Integer> datos = new HashMap<>();
        String sql = "SELECT 'Alumnos' as Tipo, COUNT(*) as Cantidad FROM Alumnos " +
                     "UNION SELECT 'Docentes' as Tipo, COUNT(*) as Cantidad FROM Docentes";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                datos.put(rs.getString("Tipo"), rs.getInt("Cantidad"));
            }
        } catch (SQLException e) { System.out.println(e.toString()); }
        return datos;
    }

    // 3. Datos para gráfico de líneas: Historial de Notificaciones
    public Map<String, Integer> obtenerHistorialNotificaciones() {
        Map<String, Integer> datos = new HashMap<>();
        String sql = "SELECT TOP 7 FechaEnvio, COUNT(*) as Total FROM Notificaciones " +
                     "GROUP BY FechaEnvio ORDER BY FechaEnvio DESC";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                datos.put(rs.getString("FechaEnvio"), rs.getInt("Total"));
            }
        } catch (SQLException e) { System.out.println(e.toString()); }
        return datos;
    }
}