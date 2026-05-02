package Controlador;

import Modelo.Alumno;
import Modelo.AlumnoDAO;
import Modelo.Horario;
import Modelo.HorarioDAO;
import Vista.AdministradorVista;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class AlumnoControlador implements ActionListener {
    private Alumno al;
    private AlumnoDAO dao;
    private AdministradorVista vista;
    DefaultTableModel modelo = new DefaultTableModel();

    public AlumnoControlador(Alumno al, AlumnoDAO dao, AdministradorVista vista) {
        this.al = al;
        this.dao = dao;
        this.vista = vista;

        // Asignar Eventos de Botones
        this.vista.btnNuevoAlu.addActionListener(this);
        this.vista.btnGuardarAlu.addActionListener(this);
        this.vista.btnModificarAlu.addActionListener(this);

        // Evento de clic en la tabla para recuperar datos
        this.vista.tableAlumnos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarFila();
            }
        });

        // Inicialización
        llenarComboHorario();
        listarAlumnos("");
        desactivarCampos();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnNuevoAlu) {
            activarCampos();
            limpiarCampos();
            vista.btnNuevoAlu.setEnabled(false);
            vista.btnGuardarAlu.setEnabled(true);
            vista.txtNombresAlu.requestFocus();
        }
        if (e.getSource() == vista.btnModificarAlu) {
        if (validarCampos()) {
            capturarDatos(); // Reutilizamos tu método para llenar el objeto 'al'
            if (dao.modificar(al)) {
                listarAlumnos(""); // Refrescar la tabla
                limpiarCampos();
                desactivarCampos();
                vista.btnNuevoAlu.setEnabled(true);
                vista.btnModificarAlu.setEnabled(false);
                JOptionPane.showMessageDialog(null, "Datos del alumno actualizados correctamente.");
            } else {
                JOptionPane.showMessageDialog(null, "Error al intentar actualizar.");
            }
        } else {
            JOptionPane.showMessageDialog(null, "Asegúrese de que los campos obligatorios no estén vacíos.");
        }
    }
        if (e.getSource() == vista.btnGuardarAlu) {
            if (validarCampos()) {
                capturarDatos();
                if (dao.registrar(al)) {
                    listarAlumnos("");
                    limpiarCampos();
                    desactivarCampos();
                    vista.btnNuevoAlu.setEnabled(true);
                    vista.btnGuardarAlu.setEnabled(false);
                    JOptionPane.showMessageDialog(null, "Alumno registrado con éxito.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Complete los campos obligatorios (Nombres y DNI).");
            }
        }
    }

    private void capturarDatos() {
    // IMPORTANTE: Recuperar el código de la fila seleccionada para que el DAO sepa qué editar
    int fila = vista.tableAlumnos.getSelectedRow();
    if (fila != -1) {
        al.setCodigo(vista.tableAlumnos.getValueAt(fila, 0).toString());
    }

    al.setNombres(vista.txtNombresAlu.getText().trim());
    al.setApellidos(vista.txtApellidosAlu.getText().trim());
    al.setDni(vista.txtDniAlu.getText().trim()); // Ahora el DAO podrá actualizar este campo
    al.setEmail(vista.txtEmailAlu.getText().trim());
    al.setTelefono(vista.txtTelefonoAlu.getText().trim());
    al.setDireccion(vista.txtDireccionAlu.getText().trim());
    al.setGrado(vista.cbxGradoAlu.getSelectedItem().toString());
    al.setSeccion(vista.cbxSeccionAlu.getSelectedItem().toString());

    Horario h = (Horario) vista.cbxHorarioAlu.getSelectedItem();
    if (h != null) al.setHorarioId(h.getId());
}
    public void listarAlumnos(String valor) {
        List<Alumno> lista = dao.listar(valor);
        modelo = (DefaultTableModel) vista.tableAlumnos.getModel();
        
        // Sincronización de cabeceras para evitar descuadre visual
        String[] titulos = {"Código", "Nombre(s)", "Apellidos", "Grado", "Sección", "DNI", "Teléfono"};
        modelo.setColumnIdentifiers(titulos);
        
        modelo.setRowCount(0);
        for (Alumno item : lista) {
            Object[] ob = new Object[7];
            ob[0] = item.getCodigo();
            ob[1] = item.getNombres();
            ob[2] = item.getApellidos();
            ob[3] = item.getGrado();
            ob[4] = item.getSeccion();
            ob[5] = item.getDni();
            ob[6] = item.getTelefono(); 
            modelo.addRow(ob);
        }
    }

    private void seleccionarFila() {
        int fila = vista.tableAlumnos.getSelectedRow();
        if (fila != -1) {
            activarCampos();
            String codigo = vista.tableAlumnos.getValueAt(fila, 0).toString();
            Alumno aluBusca = dao.buscarPorCodigo(codigo);
            vista.btnGuardarAlu.setEnabled(false); // Bloqueamos guardar
            vista.btnNuevoAlu.setEnabled(false);
        vista.btnModificarAlu.setEnabled(true); // Activamos modificar
        vista.txtDniAlu.setEnabled(true);    // Bloqueamos el DNI (no se debe editar el ID único)
            
            if (aluBusca != null) {
                vista.txtNombresAlu.setText(aluBusca.getNombres());
                vista.txtApellidosAlu.setText(aluBusca.getApellidos());
                vista.txtDniAlu.setText(aluBusca.getDni());
                vista.txtTelefonoAlu.setText(aluBusca.getTelefono());
                vista.txtDireccionAlu.setText(aluBusca.getDireccion());
                vista.txtEmailAlu.setText(aluBusca.getEmail());
                vista.cbxGradoAlu.setSelectedItem(aluBusca.getGrado());
                vista.cbxSeccionAlu.setSelectedItem(aluBusca.getSeccion());
                
                // Sincronizar Combo Horario por ID
                for (int i = 0; i < vista.cbxHorarioAlu.getItemCount(); i++) {
                    Horario h = (Horario) vista.cbxHorarioAlu.getItemAt(i);
                    if (h.getId() == aluBusca.getHorarioId()) {
                        vista.cbxHorarioAlu.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
    }
    
    
    private boolean validarCampos() {
        return !vista.txtNombresAlu.getText().isEmpty() && !vista.txtDniAlu.getText().isEmpty();
    }

    public void activarCampos() {
        vista.txtNombresAlu.setEnabled(true);
        vista.txtApellidosAlu.setEnabled(true);
        vista.txtDniAlu.setEnabled(true);
        vista.cbxHorarioAlu.setEnabled(true);
        vista.btnGuardarAlu.setEnabled(true);
        vista.txtDireccionAlu.setEnabled(true);
        vista.txtTelefonoAlu.setEnabled(true);
        vista.cbxGradoAlu.setEnabled(true);
        vista.cbxSeccionAlu.setEnabled(true);
        vista.txtEmailAlu.setEnabled(true);
    }

    public void desactivarCampos() {
        vista.txtNombresAlu.setEnabled(false);
        vista.txtApellidosAlu.setEnabled(false);
        vista.txtDniAlu.setEnabled(false);
        vista.cbxHorarioAlu.setEnabled(false);
        vista.btnGuardarAlu.setEnabled(false);
        vista.txtDireccionAlu.setEnabled(false);
        vista.txtTelefonoAlu.setEnabled(false);
        vista.cbxGradoAlu.setEnabled(false);
        vista.cbxSeccionAlu.setEnabled(false);
        vista.txtEmailAlu.setEnabled(false);
    }

    public void limpiarCampos() {
        vista.txtNombresAlu.setText("");
        vista.txtApellidosAlu.setText("");
        vista.txtDniAlu.setText("");
        vista.txtEmailAlu.setText("");
        vista.txtTelefonoAlu.setText("");
        vista.txtDireccionAlu.setText("");
    }

    public void llenarComboHorario() {
        HorarioDAO hDao = new HorarioDAO();
        List<Horario> lista = hDao.listar();
        vista.cbxHorarioAlu.removeAllItems();
        for (Horario item : lista) {
            vista.cbxHorarioAlu.addItem(item);
        }
    }
}