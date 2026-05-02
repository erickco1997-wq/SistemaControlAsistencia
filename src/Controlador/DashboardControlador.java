package Controlador;

import Modelo.DashboardDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

public class DashboardControlador {

    private DashboardDAO dao = new DashboardDAO();

    public void renderizarTodo(JPanel contenedor) {
        contenedor.removeAll();
        contenedor.setBackground(Color.WHITE);
        contenedor.setLayout(new GridLayout(3, 2, 20, 20)); // 3 filas, 2 columnas

        contenedor.add(crearBarras("Top Tardanzas (Min)", dao.getTopTardanzas(), "Persona", "Minutos"));
        contenedor.add(crearPastel("Asistencia por Grado", dao.getAsistenciaPorGrado()));
        contenedor.add(crearLinea("Flujo de Ingreso (Hoy)", dao.getHorasPico()));
        contenedor.add(crearPastel("Alumnos vs Docentes", dao.getComparativaRoles()));
        contenedor.add(crearBarras("Estado de Asistencia", dao.getEstadosAsistencia(), "Estado", "Cantidad"));
        contenedor.add(crearPanelResumen());

        contenedor.revalidate();
        contenedor.repaint();
    }

    private ChartPanel crearBarras(String titulo, Map<String, Integer> datos, String ejeX, String ejeY) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        if (datos.isEmpty()) ds.addValue(0, ejeY, "Sin Datos");
        else datos.forEach((k, v) -> ds.addValue(v, ejeY, k));
        JFreeChart chart = ChartFactory.createBarChart(titulo, ejeX, ejeY, ds, PlotOrientation.VERTICAL, false, true, false);
        estiloBlanco(chart);
        return new ChartPanel(chart);
    }

    private ChartPanel crearPastel(String titulo, Map<String, Integer> datos) {
        DefaultPieDataset ds = new DefaultPieDataset();
        datos.forEach(ds::setValue);
        JFreeChart chart = ChartFactory.createPieChart(titulo, ds, true, true, false);
        estiloBlanco(chart);
        return new ChartPanel(chart);
    }

    private ChartPanel crearLinea(String titulo, Map<Integer, Integer> datos) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        for (int i = 7; i <= 15; i++) ds.addValue(datos.getOrDefault(i, 0), "Asistencias", i + ":00");
        JFreeChart chart = ChartFactory.createLineChart(titulo, "Hora", "Cant", ds, PlotOrientation.VERTICAL, false, true, false);
        estiloBlanco(chart);
        return new ChartPanel(chart);
    }

    private JPanel crearPanelResumen() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(javax.swing.BorderFactory.createTitledBorder("Resumen General"));
        JLabel lbl = new JLabel("Total Hoy: " + dao.getTotalAsistenciasHoy());
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lbl.setForeground(new Color(0, 102, 204));
        p.add(lbl);
        return p;
    }

    private void estiloBlanco(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        chart.getPlot().setBackgroundPaint(new Color(250, 250, 250));
        chart.getPlot().setOutlinePaint(Color.LIGHT_GRAY);
        if (chart.getPlot() instanceof CategoryPlot) {
            CategoryPlot cp = chart.getCategoryPlot();
            cp.getRangeAxis().setStandardTickUnits(org.jfree.chart.axis.NumberAxis.createIntegerTickUnits());
        } else if (chart.getPlot() instanceof PiePlot) {
            ((PiePlot) chart.getPlot()).setLabelBackgroundPaint(Color.WHITE);
        }
    }
}