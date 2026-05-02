package Controlador;

import Modelo.Usuario;
import Modelo.UsuarioDAO;
import Vista.AdministradorVista;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class UsuarioControlador implements ActionListener {
    private Usuario u;
    private UsuarioDAO dao;
    private AdministradorVista vista;
    DefaultTableModel modelo = new DefaultTableModel();

    public UsuarioControlador(Usuario u, UsuarioDAO dao, AdministradorVista vista) {
        this.u = u;
        this.dao = dao;
        this.vista = vista;

        // Listeners para los botones de la pestaña Usuarios
        this.vista.btnNuevoUser.addActionListener(this);
        this.vista.btnGuardarUser.addActionListener(this);

        listarUsuarios();
        desactivarCampos();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // BOTÓN NUEVO
        if (e.getSource() == vista.btnNuevoUser) {
            activarCampos();
            limpiarCampos();
            vista.txtUserUser.requestFocus();
        }

        // BOTÓN GUARDAR
        if (e.getSource() == vista.btnGuardarUser) {
            if (validarCampos()) {
                capturarDatos();
                if (dao.registrar(u)) {
                    listarUsuarios();
                    limpiarCampos();
                    desactivarCampos();
                    JOptionPane.showMessageDialog(null, "Usuario registrado exitosamente.");
                } else {
                    JOptionPane.showMessageDialog(null, "Error al registrar el usuario.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Por favor, complete los campos obligatorios (Usuario, Password, Rol).");
            }
        }
    }

    private void capturarDatos() {
        // Seteamos los datos usando los nuevos nombres de la clase Usuario
        u.setNombreUsuario(vista.txtUserUser.getText());
        u.setContrasena(new String(vista.txtPassUser.getText())); // Si usas JPasswordField
        u.setRol(vista.cbxRolUser.getSelectedItem().toString());
        u.setDireccion(vista.txtDireccionUser.getText());
        u.setTelefono(vista.txtTelefonoUser.getText());
        u.setEmail(vista.txtEmailUser.getText());
        
        // Campos adicionales según tu tabla (ajusta los nombres de los txt si varían)
        u.setNombres(vista.txtNombreUser.getText());
        u.setApellidos(vista.txtApellidosUser.getText());
        u.setDni(vista.txtDniUser.getText());
    }

    public void listarUsuarios() {
        List<Usuario> lista = dao.listar();
        modelo = (DefaultTableModel) vista.tableUsers.getModel();
        modelo.setRowCount(0);
        // Columnas según tu imagen tab6: Código, Nombre(s), Apellidos, Usuario, Rol
        Object[] ob = new Object[5];
        for (Usuario user : lista) {
            ob[0] = user.getCodigoUsuario();
            ob[1] = user.getNombres();
            ob[2] = user.getApellidos();
            ob[3] = user.getNombreUsuario();
            ob[4] = user.getRol();
            modelo.addRow(ob);
        }
    }

    private boolean validarCampos() {
        return !vista.txtUserUser.getText().isEmpty();
    }

    public void activarCampos() {
        vista.txtUserUser.setEnabled(true);
        vista.txtPassUser.setEnabled(true);
        vista.cbxRolUser.setEnabled(true);
        vista.btnGuardarUser.setEnabled(true);
        vista.txtNombreUser.setEnabled(true);
        vista.txtApellidosUser.setEnabled(true);
        vista.txtEmailUser.setEnabled(true);
        vista.txtDireccionUser.setEnabled(true);
        vista.txtTelefonoUser.setEnabled(true);
        vista.txtDniUser.setEnabled(true);
    }

    public void desactivarCampos() {
        vista.txtUserUser.setEnabled(false);
        vista.txtPassUser.setEnabled(false);
        vista.cbxRolUser.setEnabled(false);
        vista.btnGuardarUser.setEnabled(false);
        vista.txtNombreUser.setEnabled(false);
        vista.txtApellidosUser.setEnabled(false);
        vista.txtEmailUser.setEnabled(false);
        vista.txtDireccionUser.setEnabled(false);
        vista.txtTelefonoUser.setEnabled(false);
        vista.txtDniUser.setEnabled(false);
    }

    public void limpiarCampos() {
        vista.txtUserUser.setText("");
        vista.txtPassUser.setText("");
        vista.txtNombreUser.setText("");
        vista.txtApellidosUser.setText("");
        vista.txtEmailUser.setText("");
        vista.txtDireccionUser.setText("");
        vista.txtTelefonoUser.setText("");
        vista.txtDniUser.setText("");
    }
}
