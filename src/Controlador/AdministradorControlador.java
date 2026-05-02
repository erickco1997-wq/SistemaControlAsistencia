/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.DashboardDAO;
import Modelo.Usuario;
import Modelo.UsuarioDAO;
import Vista.AdministradorVista;
import Vista.LoginVista;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.Timer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.chart.*;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.general.DefaultPieDataset;
/**
 *
 * @author ERICK
 */
public class AdministradorControlador {
    AdministradorVista vista;
    public AdministradorControlador(AdministradorVista vista) {
        this.vista = vista;
        // Llamamos al inicializador de eventos aquí
        initController();
        // Esto fuerza al GlassPane a pintar el color con transparencia

    }
    
    private void initController() {
        // Aquí enlazamos cada botón con el método navegar
        vista.btnAlumnos.addActionListener(e -> navegar(0, vista.btnAlumnos));
        vista.btnDocentes.addActionListener(e -> navegar(1, vista.btnDocentes));
        vista.btnHorarios.addActionListener(e -> navegar(2, vista.btnHorarios));
        vista.btnGraficos.addActionListener(e -> navegar(3, vista.btnGraficos));
        vista.btnDispositivos.addActionListener(e -> navegar(7, vista.btnDispositivos));
        vista.btnUsuarios.addActionListener(e -> navegar(5, vista.btnUsuarios));
        vista.btnCerrarAdmin.addActionListener(e -> cerrarSesionAdministrativa());
        
        // Estilo inicial: Seleccionamos el primer botón por defecto
        navegar(0, vista.btnAlumnos);
    }
    private void cerrarSesionAdministrativa() {
    int respuesta = javax.swing.JOptionPane.showConfirmDialog(
            vista, 
            "¿Desea cerrar la sesión de administrador?", 
            "Cerrar Sesión", 
            javax.swing.JOptionPane.YES_NO_OPTION
    );

    if (respuesta == javax.swing.JOptionPane.YES_OPTION) {
        // 1. Preparamos los componentes del Login según tu constructor en LoginControlador
        LoginVista loginV = new LoginVista();
        UsuarioDAO userDAO = new UsuarioDAO();
        Usuario modeloUsuario = new Usuario(); // El tercer parámetro que pide tu constructor

        // 2. Iniciamos el LoginControlador con los 3 parámetros requeridos
        new LoginControlador(loginV, userDAO, modeloUsuario);
        
        // 3. Mostramos la vista y destruimos la actual
        loginV.setVisible(true);
        vista.dispose(); 
    }
}
    
    public void inicializarDashboard() {
    // 1. Configuración del contenedor
    vista.pnlGraficos.setLayout(new GridLayout(2, 2, 15, 15)); // Más espacio entre gráficos
    vista.pnlGraficos.setBackground(Color.WHITE); // Fondo oscuro
    vista.pnlGraficos.removeAll();

    DashboardDAO dao = new DashboardDAO();
    Color colorCian = new Color(0, 255, 255);
    Color colorFondo = new Color(255, 255, 255);

    // --- GRÁFICO 1: BARRAS (ALUMNOS POR GRADO) ---
    DefaultCategoryDataset dsGrados = new DefaultCategoryDataset();
    dao.obtenerAlumnosPorGrado().forEach((grado, total) -> dsGrados.addValue(total, "Alumnos", grado));
    JFreeChart barraGrados = ChartFactory.createBarChart("Alumnos por Grado", "", "Cantidad", dsGrados, PlotOrientation.VERTICAL, false, true, false);
    estilizarGrafico(barraGrados, colorCian);
    vista.pnlGraficos.add(new ChartPanel(barraGrados));

    // --- GRÁFICO 2: PASTEL (COMUNIDAD) ---
    DefaultPieDataset dsRatio = new DefaultPieDataset();
    dao.obtenerRatioComunidad().forEach(dsRatio::setValue);
    JFreeChart pastelRatio = ChartFactory.createPieChart("Comunidad Educativa", dsRatio, true, true, false);
    estilizarPie(pastelRatio);
    vista.pnlGraficos.add(new ChartPanel(pastelRatio));

    // --- GRÁFICO 3: LÍNEAS (NOTIFICACIONES) ---
    DefaultCategoryDataset dsNotif = new DefaultCategoryDataset();
    dao.obtenerHistorialNotificaciones().forEach((fecha, total) -> dsNotif.addValue(total, "Mensajes", fecha));
    JFreeChart lineaNotif = ChartFactory.createLineChart("Actividad de Notificaciones", "Días", "Mensajes", dsNotif);
    estilizarGrafico(lineaNotif, colorCian);
    vista.pnlGraficos.add(new ChartPanel(lineaNotif));

    // --- GRÁFICO 4: BARRAS (ALUMNOS POR SECCIÓN) ---
    DefaultCategoryDataset dsSeccion = new DefaultCategoryDataset();
    dao.obtenerAlumnosPorSeccion().forEach((sec, total) -> dsSeccion.addValue(total, "Alumnos", sec));
    JFreeChart barraSec = ChartFactory.createBarChart("Distribución por Sección", "", "Total", dsSeccion);
    estilizarGrafico(barraSec, new Color(150, 0, 255)); // Morado para variar
    vista.pnlGraficos.add(new ChartPanel(barraSec));

    vista.pnlGraficos.updateUI();
}

// Método "Hacker" para estilizar todos los gráficos de golpe
private void estilizarGrafico(JFreeChart chart, Color colorSerie) {
    chart.setBackgroundPaint(Color.WHITE);
    chart.getTitle().setPaint(Color.WHITE);
    chart.getCategoryPlot().setBackgroundPaint(Color.WHITE);
    chart.getCategoryPlot().setDomainGridlinePaint(Color.GRAY);
    chart.getCategoryPlot().setRangeGridlinePaint(Color.GRAY);
    
    // Cambiar color de las barras/líneas
    if (chart.getCategoryPlot().getRenderer() instanceof BarRenderer) {
        BarRenderer renderer = (BarRenderer) chart.getCategoryPlot().getRenderer();
        renderer.setSeriesPaint(0, colorSerie);
    }
}

private void estilizarPie(JFreeChart chart) {
    chart.setBackgroundPaint(Color.WHITE);
    chart.getTitle().setPaint(Color.WHITE);
    PiePlot plot = (PiePlot) chart.getPlot();
    plot.setBackgroundPaint(Color.WHITE);
    plot.setLabelBackgroundPaint(new Color(45, 45, 45));
    plot.setLabelPaint(Color.WHITE);
}
    
    public void navegar(int indiceTab, JButton botonPresionado) {
    // 1. Cambiar el contenido central
    vista.jTabbedPane1.setSelectedIndex(indiceTab);
    if (indiceTab == 3) {
        inicializarDashboard();
    }
    
    // 2. Colores del tema SisVision
    Color fondoLateral = new Color(240, 240, 240); // El gris oscuro de tu barra
    Color fondoSeleccion = new Color(70, 70, 70); 
    Color cianSisVision = new Color(0, 255, 255); 
    
    // 3. Arreglo con TODOS los botones de la AdministradorVista
    JButton[] botonesMenu = {
        vista.btnAlumnos, 
        vista.btnDocentes, 
        vista.btnHorarios, 
        vista.btnGraficos, 
        vista.btnDispositivos, 
        vista.btnUsuarios
    };
    
    // 4. Ciclo para resetear estilos y resaltar el seleccionado
    for (JButton btn : botonesMenu) {
        if (btn == botonPresionado) {
            btn.setBackground(fondoSeleccion);
            btn.setForeground(fondoLateral);
            // Línea de resalte lateral de 5px
            btn.setBorder(BorderFactory.createMatteBorder(0, 5, 0, 0, cianSisVision));
        } else {
            btn.setForeground(new Color(0,0,0));
            btn.setBackground(fondoLateral);
            btn.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
        }
    }
}
}
