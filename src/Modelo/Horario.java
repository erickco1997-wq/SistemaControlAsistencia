package Modelo;
import java.sql.Time;

public class Horario {
    private int id;
    private String codigo;
    private Time horaEntrada;
    private Time horaSalida;
    private String nivel;
    private String grado;
    private String seccion;

    public Horario() {}

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Time getHoraEntrada() { return horaEntrada; }
    public void setHoraEntrada(Time horaEntrada) { this.horaEntrada = horaEntrada; }
    public Time getHoraSalida() { return horaSalida; }
    public void setHoraSalida(Time horaSalida) { this.horaSalida = horaSalida; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public String getGrado() { return grado; }
    public void setGrado(String grado) { this.grado = grado; }
    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }

    @Override
    public String toString() {
        // Formato para los ComboBox de Alumnos y Docentes
        return horaEntrada + " - " + horaSalida + " (" + nivel + ")";
    }
}