package Modelo;

public class Asistencia {
    private String codigo;
    private String tipo;
    private String nombres;
    private String apellidos;
    private String dni;
    private String horaIngreso;
    private String horaSalida;
    private String estado;         // Puntual, Tarde, Falto
    private int minutosTardanza;   // Para el reporte final
    private String grado;          // Solo para Alumnos
    private String seccion;        // Solo para Alumnos

    public Asistencia() {}

    // Getters y Setters
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getHoraIngreso() { return horaIngreso; }
    public void setHoraIngreso(String horaIngreso) { this.horaIngreso = horaIngreso; }

    public String getHoraSalida() { return horaSalida; }
    public void setHoraSalida(String horaSalida) { this.horaSalida = horaSalida; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public int getMinutosTardanza() { return minutosTardanza; }
    public void setMinutosTardanza(int minutosTardanza) { this.minutosTardanza = minutosTardanza; }

    public String getGrado() { return grado; }
    public void setGrado(String grado) { this.grado = grado; }

    public String getSeccion() { return seccion; }
    public void setSeccion(String seccion) { this.seccion = seccion; }
}