package Controlador;

import Vista.AdministradorVista;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class GlobalReloadControlador implements ChangeListener {
    private AdministradorVista vista;
    private AlumnoControlador alu;
    private DocenteControlador doc;
    private HorarioControlador hor;
    private UsuarioControlador usu;
    private AlumnoQRControlador aluQR;
    private DocenteQRControlador docQR;

    public GlobalReloadControlador(AdministradorVista vista, AlumnoControlador alu, 
                                   DocenteControlador doc, HorarioControlador hor, 
                                   UsuarioControlador usu, AlumnoQRControlador aluQR,
                                   DocenteQRControlador docQR) {
        this.vista = vista;
        this.alu = alu;
        this.doc = doc;
        this.hor = hor;
        this.usu = usu;
        this.aluQR = aluQR;
        this.docQR = docQR;

        // Escuchamos el JTabbedPane (Recuerda ponerlo como PUBLIC en la Vista)
        this.vista.jTabbedPane1.addChangeListener(this);
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        int tabIndex = vista.jTabbedPane1.getSelectedIndex();

        switch (tabIndex) {
            case 1: // Registro Alumnos
                if (alu != null) alu.listarAlumnos(""); 
                break;
            case 0: // Registro Docentes
                if (doc != null) doc.listarDocentes("");
                break;
            case 2: // Horarios
                if (hor != null) hor.listarHorarios();
                break;
            case 4: // Pestaña Generar QR Alumnos
                if (aluQR != null) {
                    aluQR.listarTablaSuperior();
                    // CORRECCIÓN: Quitamos el parámetro "" porque ahora escanea la carpeta directamente
                    aluQR.actualizarTablaInferior(); 
                }
                break;
            case 6: // Pestaña Generar QR Docentes
                if (docQR != null) {
                    docQR.listarTablaSuperior();
                    docQR.listarTablaInferior();
                }
                break;
            case 5: // Pestaña Usuarios
                if (usu != null) usu.listarUsuarios();
                break;
        }
    }
}