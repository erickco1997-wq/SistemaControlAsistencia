package Modelo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AsistenciaDAO {
    Conexion conectar = new Conexion();
    Connection con;
    PreparedStatement ps;
    ResultSet rs;

    // --- MÉTODOS DE REGISTRO INDIVIDUAL ---

    public boolean registrarEntrada(String codigo, String estado, int minutos) {
        String tabla = codigo.startsWith("A") ? "AsistenciaAlumnos" : "AsistenciaDocentes";
        String idCol = codigo.startsWith("A") ? "AlumnoID" : "DocenteID";
        String refTabla = codigo.startsWith("A") ? "Alumnos" : "Docentes";
        String refCodCol = codigo.startsWith("A") ? "CodigoAlumno" : "CodigoDocente";

        String sql = "INSERT INTO " + tabla + " (" + idCol + ", Fecha, HoraIngreso, EstadoAsistencia, MinutosTardanza) "
                   + "SELECT " + idCol + ", CAST(GETDATE() AS DATE), CAST(GETDATE() AS TIME), ?, ? "
                   + "FROM " + refTabla + " WHERE " + refCodCol + " = ?";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, estado);
            ps.setInt(2, minutos);
            ps.setString(3, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean registrarSalida(String codigo) {
        String tabla = codigo.startsWith("A") ? "AsistenciaAlumnos" : "AsistenciaDocentes";
        String idCol = codigo.startsWith("A") ? "AlumnoID" : "DocenteID";
        String refTabla = codigo.startsWith("A") ? "Alumnos" : "Docentes";
        String refCodCol = codigo.startsWith("A") ? "CodigoAlumno" : "CodigoDocente";

        String sql = "UPDATE " + tabla + " SET HoraSalida = CAST(GETDATE() AS TIME) "
                   + "WHERE " + idCol + " = (SELECT " + idCol + " FROM " + refTabla + " WHERE " + refCodCol + " = ?) "
                   + "AND Fecha = CAST(GETDATE() AS DATE) AND HoraSalida IS NULL";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    // --- MÉTODOS PARA "CERRAR INGRESO" (WhatsApp e Inasistencias) ---

    public void registrarInasistenciasMasivas() {
    // 1. AlumnoID, 2. Fecha, 3. HoraIngreso, 4. EstadoAsistencia, 5. MinutosTardanza
    String sqlAlu = "INSERT INTO AsistenciaAlumnos (AlumnoID, Fecha, HoraIngreso, EstadoAsistencia, MinutosTardanza) " +
                    "SELECT AlumnoID, CAST(GETDATE() AS DATE), '00:00:00', 'Falta', 0 FROM Alumnos " +
                    "WHERE Estado = 1 AND AlumnoID NOT IN (SELECT AlumnoID FROM AsistenciaAlumnos WHERE Fecha = CAST(GETDATE() AS DATE))";
    
    String sqlDoc = "INSERT INTO AsistenciaDocentes (DocenteID, Fecha, HoraIngreso, EstadoAsistencia, MinutosTardanza) " +
                    "SELECT DocenteID, CAST(GETDATE() AS DATE), '00:00:00', 'Falta', 0 FROM Docentes " +
                    "WHERE Estado = 1 AND DocenteID NOT IN (SELECT DocenteID FROM AsistenciaDocentes WHERE Fecha = CAST(GETDATE() AS DATE))";
    try {
        con = conectar.getConexion();
        con.setAutoCommit(false);
        
        ps = con.prepareStatement(sqlAlu); 
        int filasAlu = ps.executeUpdate();
        
        ps = con.prepareStatement(sqlDoc); 
        int filasDoc = ps.executeUpdate();
        
        con.commit();
        System.out.println("DEBUG: Proceso completado. Alumnos: " + filasAlu + " | Docentes: " + filasDoc);
        
    } catch (SQLException e) { 
        System.err.println("ERROR SQL al registrar faltas: " + e.getMessage());
        try { if(con != null) con.rollback(); } catch (Exception ex) {} 
    } finally {
        try { if(ps != null) ps.close(); } catch (Exception e) {}
    }
}

    public List<Object> obtenerInasistentes(String tipo) {
    List<Object> lista = new ArrayList<>();
    boolean esAlu = tipo.equals("A");
    
    // Ahora buscamos a los que tienen estado 'Falta' en la tabla de asistencia de HOY
    String sql = esAlu 
        ? "SELECT r.CodigoAlumno, r.Nombres, r.Telefono FROM Alumnos r " +
          "INNER JOIN AsistenciaAlumnos a ON r.AlumnoID = a.AlumnoID " +
          "WHERE a.Fecha = CAST(GETDATE() AS DATE) AND a.EstadoAsistencia = 'Falta'"
        : "SELECT r.CodigoDocente, r.Nombres, r.Telefono FROM Docentes r " +
          "INNER JOIN AsistenciaDocentes a ON r.DocenteID = a.DocenteID " +
          "WHERE a.Fecha = CAST(GETDATE() AS DATE) AND a.EstadoAsistencia = 'Falta'";
    try {
        con = conectar.getConexion();
        ps = con.prepareStatement(sql);
        rs = ps.executeQuery();
        while (rs.next()) {
            if (esAlu) {
                Alumno al = new Alumno();
                al.setCodigo(rs.getString(1));
                al.setNombres(rs.getString(2));
                al.setTelefono(rs.getString(3));
                lista.add(al);
            } else {
                Docente doc = new Docente();
                doc.setCodigo(rs.getString(1));
                doc.setNombres(rs.getString(2));
                doc.setTelefono(rs.getString(3));
                lista.add(doc);
            }
        }
    } catch (SQLException e) { System.err.println(e); }
    return lista;
}
    // --- MÉTODOS PARA "CERRAR DÍA" (Reportes Excel) ---

    public List<Asistencia> listarAsistenciaHoy() {
        List<Asistencia> lista = new ArrayList<>();
        String sql = "SELECT A.CodigoAlumno as Codigo, 'Alumno' as Tipo, A.Nombres, A.Apellidos, A.DNI, " +
                     "CONVERT(VARCHAR(8), AA.HoraIngreso, 108) as Ingreso, CONVERT(VARCHAR(8), AA.HoraSalida, 108) as Salida, " +
                     "AA.EstadoAsistencia, AA.MinutosTardanza, A.Grado, A.Seccion " +
                     "FROM AsistenciaAlumnos AA INNER JOIN Alumnos A ON AA.AlumnoID = A.AlumnoID WHERE AA.Fecha = CAST(GETDATE() AS DATE) " +
                     "UNION ALL " +
                     "SELECT D.CodigoDocente as Codigo, 'Docente' as Tipo, D.Nombres, D.Apellidos, D.DNI, " +
                     "CONVERT(VARCHAR(8), AD.HoraIngreso, 108) as Ingreso, CONVERT(VARCHAR(8), AD.HoraSalida, 108) as Salida, " +
                     "AD.EstadoAsistencia, AD.MinutosTardanza, 'N/A', 'N/A' " +
                     "FROM AsistenciaDocentes AD INNER JOIN Docentes D ON AD.DocenteID = D.DocenteID WHERE AD.Fecha = CAST(GETDATE() AS DATE)";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Asistencia as = new Asistencia();
                as.setCodigo(rs.getString("Codigo"));
                as.setTipo(rs.getString("Tipo"));
                as.setNombres(rs.getString("Nombres"));
                as.setApellidos(rs.getString("Apellidos"));
                as.setDni(rs.getString("DNI"));
                as.setHoraIngreso(rs.getString("Ingreso"));
                as.setHoraSalida(rs.getString("Salida"));
                as.setEstado(rs.getString("EstadoAsistencia"));
                as.setMinutosTardanza(rs.getInt("MinutosTardanza"));
                as.setGrado(rs.getString(10));
                as.setSeccion(rs.getString(11));
                lista.add(as);
            }
        } catch (SQLException e) { System.err.println(e); }
        return lista;
    }

    // Busca este método en tu AsistenciaDAO.java y reemplázalo:
public ResultSet obtenerResumenMensual(String tipo, int mes, int anio) {
    boolean esAlu = tipo.equals("A");
    String tablaAsis = esAlu ? "AsistenciaAlumnos" : "AsistenciaDocentes";
    String tablaRef = esAlu ? "Alumnos" : "Docentes";
    String idCol = esAlu ? "AlumnoID" : "DocenteID";

    // CAMBIO CLAVE: Cambié 'Puntual' por 'Temprano' en el SUM
    // También agregué 'Falto' para que coincida con tu método registrarInasistenciasMasivas
    String sql = "SELECT r.Nombres, r.Apellidos, r.DNI, " + (esAlu ? "r.Grado, r.Seccion, " : "") +
                 "SUM(CASE WHEN a.EstadoAsistencia = 'Temprano' THEN 1 ELSE 0 END) as Puntuales, " +
                 "SUM(CASE WHEN a.EstadoAsistencia = 'Tarde' THEN 1 ELSE 0 END) as Tardanzas, " +
                 "SUM(CASE WHEN a.EstadoAsistencia IN ('Falta', 'Falto') THEN 1 ELSE 0 END) as Faltas, " +
                 "SUM(ISNULL(a.MinutosTardanza, 0)) as TotalMinutos " +
                 "FROM " + tablaRef + " r " +
                 "LEFT JOIN " + tablaAsis + " a ON r." + idCol + " = a." + idCol + 
                 " AND MONTH(a.Fecha) = ? AND YEAR(a.Fecha) = ? " +
                 "WHERE r.Estado = 1 " +
                 "GROUP BY r.Nombres, r.Apellidos, r.DNI" + (esAlu ? ", r.Grado, r.Seccion" : "");
    try {
        con = conectar.getConexion();
        ps = con.prepareStatement(sql);
        ps.setInt(1, mes);
        ps.setInt(2, anio);
        return ps.executeQuery();
    } catch (SQLException e) { 
        System.err.println("Error en Resumen Mensual: " + e.getMessage());
        return null; 
    }
}

    // --- UTILITARIOS ---

    public Alumno obtenerDatosNotificacion(String codigo) {
        String tabla = codigo.startsWith("A") ? "Alumnos" : "Docentes";
        String colCod = codigo.startsWith("A") ? "CodigoAlumno" : "CodigoDocente";
        String sql = "SELECT Nombres, Telefono FROM " + tabla + " WHERE " + colCod + " = ?";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();
            if (rs.next()) {
                Alumno alu = new Alumno();
                alu.setNombres(rs.getString("Nombres"));
                alu.setTelefono(rs.getString("Telefono"));
                return alu;
            }
        } catch (SQLException e) { System.err.println(e); }
        return null;
    }

    public boolean verificarSiTieneEntrada(String codigo) {
        String tabla = codigo.startsWith("A") ? "AsistenciaAlumnos" : "AsistenciaDocentes";
        String idCol = codigo.startsWith("A") ? "AlumnoID" : "DocenteID";
        String refTabla = codigo.startsWith("A") ? "Alumnos" : "Docentes";
        String refCodCol = codigo.startsWith("A") ? "CodigoAlumno" : "CodigoDocente";

        String sql = "SELECT 1 FROM " + tabla + " AA INNER JOIN " + refTabla + " R ON AA." + idCol + " = R." + idCol 
                   + " WHERE R." + refCodCol + " = ? AND AA.Fecha = CAST(GETDATE() AS DATE)";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) { return false; }
    }

    public String obtenerHoraEntradaProgramada(String codigo) {
        String sql = codigo.startsWith("A") 
            ? "SELECT H.HoraEntrada FROM Horarios H INNER JOIN Alumnos A ON A.HorarioID = H.HorarioID WHERE A.CodigoAlumno = ?"
            : "SELECT H.HoraEntrada FROM Horarios H INNER JOIN Docentes D ON D.HorarioID = H.HorarioID WHERE D.CodigoDocente = ?";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            ps.setString(1, codigo);
            rs = ps.executeQuery();
            if (rs.next()) return rs.getString("HoraEntrada");
        } catch (SQLException e) { System.err.println(e); }
        return "08:00:00";
    }

    public boolean verificarSiIngresoYaCerro() {
        String sql = "SELECT COUNT(*) FROM AsistenciaAlumnos WHERE Fecha = CAST(GETDATE() AS DATE) AND EstadoAsistencia = 'Falto'";
        try {
            con = conectar.getConexion();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) { System.err.println(e); }
        return false;
    }
}