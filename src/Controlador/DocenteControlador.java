package Controlador;

import Modelo.Docente;
import Modelo.DocenteDAO;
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

public class DocenteControlador implements ActionListener {
    private Docente doc;
    private DocenteDAO dao;
    private AdministradorVista vista;
    DefaultTableModel modelo = new DefaultTableModel();

    public DocenteControlador(Docente doc, DocenteDAO dao, AdministradorVista vista) {
        this.doc = doc;
        this.dao = dao;
        this.vista = vista;

        this.vista.btnNuevoDoc.addActionListener(this);
        this.vista.btnGuardarDoc.addActionListener(this);

        this.vista.tableDocentes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seleccionarFila();
            }
        });

        llenarComboHorario();
        listarDocentes("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnNuevoDoc) {
            limpiarCampos();
            activarCampos();
            vista.txtNombresDoc.requestFocus();
            vista.btnNuevoDoc.setEnabled(false);
            vista.btnGuardarDoc.setEnabled(true);
        }

        if (e.getSource() == vista.btnGuardarDoc) {
            capturarDatos();
            if (dao.registrar(doc)) {
                listarDocentes("");
                limpiarCampos();
                vista.btnNuevoDoc.setEnabled(true);
                vista.btnGuardarDoc.setEnabled(false);
                JOptionPane.showMessageDialog(null, "Docente registrado.");
            }
            
        }
    }

    private void capturarDatos() {
        doc.setNombres(vista.txtNombresDoc.getText().trim());
        doc.setApellidos(vista.txtApellidosDoc.getText().trim());
        doc.setDni(vista.txtDniDoc.getText().trim());
        doc.setEmail(vista.txtEmailDoc.getText().trim());
        doc.setTelefono(vista.txtTelefonoDoc.getText().trim());
        doc.setDireccion(vista.txtDireccionDoc.getText().trim());
        doc.setEspecialidad(vista.txtEspecialidadDoc.getText().trim()); // <-- Captura del nuevo TextField
        
        Horario h = (Horario) vista.cbxHorarioDoc.getSelectedItem();
        if (h != null) doc.setHorarioId(h.getId());
    }

    public void listarDocentes(String valor) {
        List<Docente> lista = dao.listar(valor);
        modelo = (DefaultTableModel) vista.tableDocentes.getModel();
        
        // Agregamos "Especialidad" a los títulos de la tabla
        String[] titulos = {"Código", "Nombre(s)", "Apellidos", "DNI", "Especialidad", "Horarios"};
        modelo.setColumnIdentifiers(titulos);
        
        modelo.setRowCount(0);
        for (Docente d : lista) {
            Object[] ob = new Object[6];
            ob[0] = d.getCodigo();
            ob[1] = d.getNombres();
            ob[2] = d.getApellidos();
            ob[3] = d.getDni();
            ob[4] = d.getEspecialidad(); // <-- Mostrar especialidad en lugar de teléfono (o ajusta según prefieras)
            ob[5] = d.getNombreHorario();
            modelo.addRow(ob);
        }
    }
    private void seleccionarFila() {
        int fila = vista.tableDocentes.getSelectedRow();
        if (fila != -1) {
            String codigo = vista.tableDocentes.getValueAt(fila, 0).toString();
            Docente dBusca = dao.buscarPorCodigo(codigo);
            if (dBusca != null) {
                vista.txtNombresDoc.setText(dBusca.getNombres());
                vista.txtApellidosDoc.setText(dBusca.getApellidos());
                vista.txtDniDoc.setText(dBusca.getDni());
                vista.txtTelefonoDoc.setText(dBusca.getTelefono());
                vista.txtDireccionDoc.setText(dBusca.getDireccion());
                vista.txtEmailDoc.setText(dBusca.getEmail());
                
                for (int i = 0; i < vista.cbxHorarioDoc.getItemCount(); i++) {
                    Horario h = (Horario) vista.cbxHorarioDoc.getItemAt(i);
                    if (h.getId() == dBusca.getHorarioId()) {
                        vista.cbxHorarioDoc.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
    }

    public void llenarComboHorario() {
        HorarioDAO hDao = new HorarioDAO();
        List<Horario> lista = hDao.listar();
        vista.cbxHorarioDoc.removeAllItems();
        for (Horario item : lista) {
            vista.cbxHorarioDoc.addItem(item);
        }
    }

    public void limpiarCampos() {
        vista.txtEspecialidadDoc.setText("");
        vista.txtNombresDoc.setText("");
        vista.txtApellidosDoc.setText("");
        vista.txtDniDoc.setText("");
        vista.txtEmailDoc.setText("");
        vista.txtTelefonoDoc.setText("");
        vista.txtDireccionDoc.setText("");
    }
    public void activarCampos(){
        vista.txtApellidosDoc.setEnabled(true);
        vista.txtNombresDoc.setEnabled(true);
        vista.txtDireccionDoc.setEnabled(true);
        vista.txtTelefonoDoc.setEnabled(true);
        vista.txtEmailDoc.setEnabled(true);
        vista.txtDniDoc.setEnabled(true);
        vista.cbxHorarioDoc.setEnabled(true);
        vista.txtEspecialidadDoc.setEnabled(true);
    }
    public void desactivarCampos(){
        vista.txtApellidosDoc.setEnabled(false);
        vista.txtNombresDoc.setEnabled(false);
        vista.txtDireccionDoc.setEnabled(false);
        vista.txtTelefonoDoc.setEnabled(false);
        vista.txtEmailDoc.setEnabled(false);
        vista.cbxHorarioDoc.setEnabled(false);
        vista.txtDniDoc.setEnabled(false);
        vista.txtEspecialidadDoc.setEnabled(false);
    }
}