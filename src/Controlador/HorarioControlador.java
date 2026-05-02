package Controlador;

import Modelo.Horario;
import Modelo.HorarioDAO;
import Vista.AdministradorVista;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Time;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class HorarioControlador implements ActionListener {
    private Horario h;
    private HorarioDAO dao;
    private AdministradorVista vista;
    private AlumnoControlador alCtrl;
    private DocenteControlador docCtrl;
    DefaultTableModel modelo = new DefaultTableModel();

    public HorarioControlador(Horario h, HorarioDAO dao, AdministradorVista vista, AlumnoControlador alCtrl, DocenteControlador docCtrl) {
        this.h = h;
        this.dao = dao;
        this.vista = vista;
        this.alCtrl = alCtrl;
        this.docCtrl = docCtrl;
        
        // Listeners de botones de la interfaz
        this.vista.btnNuevoHorario.addActionListener(this);
        this.vista.btnGuardarHorario.addActionListener(this);
        
        listarHorarios();
        desactivarCampos();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnNuevoHorario) {
            activarCampos();
            limpiarCampos();
            vista.txtHoraEnt.requestFocus();
        }

        if (e.getSource() == vista.btnGuardarHorario) {
            if (validarVacios()) {
                try {
                    String hEntStr = vista.txtHoraEnt.getText() + ":" + vista.txtMinEnt.getText() + ":00";
                    String hSalStr = vista.txtHoraSal.getText() + ":" + vista.txtMinSal.getText() + ":00";

                    h.setHoraEntrada(Time.valueOf(hEntStr));
                    h.setHoraSalida(Time.valueOf(hSalStr));
                    h.setNivel(vista.cbxNivelHorario.getSelectedItem().toString());
                    h.setGrado(vista.cbxGradoHorario.getSelectedItem().toString());
                    h.setSeccion(vista.cbxSeccionHorario.getSelectedItem().toString());

                    if (dao.registrar(h)) {
                        listarHorarios();
                        // Refrescar ComboBox en pestañas dependientes
                        if (alCtrl != null) alCtrl.llenarComboHorario();
                        if (docCtrl != null) docCtrl.llenarComboHorario();
                        
                        limpiarCampos();
                        desactivarCampos();
                        JOptionPane.showMessageDialog(null, "Horario guardado correctamente.");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error: Formato de hora inválido.");
                }
            }
        }
    }

    public void listarHorarios() {
        List<Horario> lista = dao.listar();
        modelo = (DefaultTableModel) vista.tableHorarios.getModel();
        
        // Sincronización con las 4 columnas: Código, Nivel, Entrada, Salida
        String[] titulos = {"Código", "Nivel", "Hora Entrada", "Hora Salida"};
        modelo.setColumnIdentifiers(titulos);
        
        modelo.setRowCount(0);
        for (Horario hor : lista) {
            Object[] ob = new Object[4];
            ob[0] = hor.getCodigo();
            ob[1] = hor.getNivel();
            ob[2] = hor.getHoraEntrada();
            ob[3] = hor.getHoraSalida();
            modelo.addRow(ob);
        }
    }

    // Métodos de apoyo para la interfaz
    public void activarCampos() { 
        vista.txtHoraEnt.setEnabled(true);
        vista.txtHoraSal.setEnabled(true);
        vista.txtMinEnt.setEnabled(true);
        vista.txtMinSal.setEnabled(true);
        vista.cbxGradoHorario.setEnabled(true);
        vista.cbxSeccionHorario.setEnabled(true);
        vista.cbxNivelHorario.setEnabled(true);
        vista.btnGuardarHorario.setEnabled(true);
    vista.btnNuevoHorario.setEnabled(false);
        }
    public void desactivarCampos() { 
    vista.txtHoraEnt.setEnabled(false);
        vista.txtHoraSal.setEnabled(false);
        vista.txtMinEnt.setEnabled(false);
        vista.txtMinSal.setEnabled(false);
        vista.cbxGradoHorario.setEnabled(false);
        vista.cbxSeccionHorario.setEnabled(false);
        vista.cbxNivelHorario.setEnabled(false);
    vista.btnGuardarHorario.setEnabled(false);
    vista.btnNuevoHorario.setEnabled(true);}
    public void limpiarCampos() {
    vista.txtHoraEnt.setText("");
    vista.txtMinEnt.setText("");
    vista.txtHoraSal.setText("");
    vista.txtMinSal.setText("");
    // Reiniciar combos a la primera opción
    vista.cbxNivelHorario.setSelectedIndex(0);
    vista.cbxGradoHorario.setSelectedIndex(0);
    vista.cbxSeccionHorario.setSelectedIndex(0);
}
    private boolean validarVacios() {
    // Verificar que los campos de texto no estén vacíos
    if (vista.txtHoraEnt.getText().isEmpty() || vista.txtMinEnt.getText().isEmpty() ||
        vista.txtHoraSal.getText().isEmpty() || vista.txtMinSal.getText().isEmpty()) {
        JOptionPane.showMessageDialog(null, "Debe completar todos los campos de hora y minutos.");
        return false;
    }

    // Verificar que se haya seleccionado algo en los ComboBox
    // Asumiendo que el índice 0 es un mensaje tipo "Seleccione..."
    

    return true;
}
}