package Controlador;

import Modelo.*;
import Vista.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JOptionPane;

public class LoginControlador implements ActionListener {

    private LoginVista vista;
    private UsuarioDAO dao;
    private Usuario mod;

    public LoginControlador(LoginVista vista, UsuarioDAO dao, Usuario mod) {
        this.vista = vista;
        this.dao = dao;
        this.mod = mod;
        
        // Evento del botón
        this.vista.btnIngresar.addActionListener(this);

        // Evento de la tecla Enter en el campo de contraseña
        this.vista.txtPass.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    procesarLogin();
                }
            }
        });
        
        // Opcional: Enter también en el campo de usuario
        this.vista.txtUser.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    procesarLogin();
                }
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnIngresar) {
            procesarLogin();
        }
    }

    // Método centralizado para el login
    private void procesarLogin() {
        String user = vista.txtUser.getText().trim();
        String pass = new String(vista.txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Por favor, complete todos los campos.");
            return;
        }

        mod = dao.login(user, pass);

        if (mod != null) {
            if (mod.getRol().equalsIgnoreCase("Administrador")) {
                abrirAdministrador();
            } else if (mod.getRol().equalsIgnoreCase("Asistente")) {
                abrirAsistente();
            }
        } else {
            JOptionPane.showMessageDialog(null, "Acceso Denegado: Usuario o contraseña incorrectos.");
        }
    }

    private void abrirAdministrador() {
        AdministradorVista admin = new AdministradorVista();
        AdministradorControlador control = new AdministradorControlador(admin);
        AlumnoDAO aluDao = new AlumnoDAO();
        DocenteDAO docDao = new DocenteDAO();
        HorarioDAO horDao = new HorarioDAO();
        UsuarioDAO usuDao = new UsuarioDAO();

        AlumnoControlador alCtrl = new AlumnoControlador(new Alumno(), aluDao, admin);
        DocenteControlador docCtrl = new DocenteControlador(new Docente(), docDao, admin);
        HorarioControlador horCtrl = new HorarioControlador(new Horario(), horDao, admin, alCtrl, docCtrl);
        UsuarioControlador usuCtrl = new UsuarioControlador(new Usuario(), usuDao, admin);
        
        AlumnoQRControlador aluQR = new AlumnoQRControlador(admin, aluDao);
        DocenteQRControlador docQR = new DocenteQRControlador(admin, docDao);
        
        // Activamos la recarga automática por Tabs
        new GlobalReloadControlador(admin, alCtrl, docCtrl, horCtrl, usuCtrl, aluQR, docQR);
        
        admin.setVisible(true);
        this.vista.dispose();
    }

    private void abrirAsistente() {
        AsistenteVista asistente = new AsistenteVista();
        new AsistenteControlador(asistente, new AsistenciaDAO());
        asistente.setVisible(true);
        this.vista.dispose();
    }
}