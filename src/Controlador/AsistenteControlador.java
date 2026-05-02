package Controlador;

import Modelo.*;
import Servicios.NotificationService;
import Vista.AsistenteVista;
import Vista.LoginVista;
import com.github.sarxos.webcam.*;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.*;
import java.sql.ResultSet; // IMPORTANTE: Para evitar ambigüedad
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.apache.poi.ss.usermodel.Sheet; // Importa uno por uno los de POI
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class AsistenteControlador {
    private AsistenteVista vista;
    private AsistenciaDAO asisDao;
    private DashboardControlador controlDash;
    private Webcam webcam = null;
    private boolean isScanning = false;
    private boolean mostrarPuntoVerde = false;
    private JTable tablaEspejo;

    public AsistenteControlador(AsistenteVista vista, AsistenciaDAO asisDao) {
        this.vista = vista;
        this.asisDao = asisDao;
        this.controlDash = new DashboardControlador();
        initController();
    }

    private void initController() {
        vista.btnEscanearIngreso.addActionListener(e -> abrirCamaraContinuo("INGRESO"));
        vista.btnEscanearSalida.addActionListener(e -> abrirCamaraContinuo("SALIDA"));
        vista.btnCerrarIngreso.addActionListener(e -> manejarCerrarIngreso());
        vista.btnCerrarDia.addActionListener(e -> manejarCerrarDia()); // Nuevo botón
        vista.btnControlAsis.addActionListener(e -> navegar(3, vista.btnControlAsis));
        vista.btnGraficosAsis.addActionListener(e -> navegar(2, vista.btnGraficosAsis));
        vista.btnCerrarAsistente.addActionListener(e -> cerrarSesionAsistente());
        navegar(3, vista.btnControlAsis);
        if (asisDao.verificarSiIngresoYaCerro()) bloquearIngresoActivarSalida();
        listarTablaAsistencia();
    }
    private void cerrarSesionAsistente() {
    int respuesta = javax.swing.JOptionPane.showConfirmDialog(
            vista, 
            "¿Desea cerrar la sesión de asistente?", 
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
    

    private void manejarCerrarIngreso() {
    int confirm = JOptionPane.showConfirmDialog(vista, "¿Finalizar el proceso de ingreso y registrar faltas?", "SISTEMA", JOptionPane.YES_NO_OPTION);
    
    if (confirm == JOptionPane.YES_OPTION) {
        // PASO 1: Registro automático en la Base de Datos
        asisDao.registrarInasistenciasMasivas();
        
        // Actualizamos la interfaz de inmediato
        bloquearIngresoActivarSalida();
        listarTablaAsistencia();
        
        // PASO 2: Pregunta para enviar WhatsApp
        int enviarMsg = JOptionPane.showConfirmDialog(vista, "Faltas registradas. ¿Desea enviar las notificaciones por WhatsApp ahora?", "Notificaciones de Inasistencia", JOptionPane.YES_NO_OPTION);
        
        if (enviarMsg == JOptionPane.YES_OPTION) {
            String fecha = LocalDate.now().toString();
            
            // Notificar Alumnos
            List<Object> alumnos = asisDao.obtenerInasistentes("A");
            for(Object o : alumnos) {
                Alumno a = (Alumno) o;
                // Verificamos que tenga teléfono antes de intentar enviar
                if(a.getTelefono() != null && !a.getTelefono().isEmpty()) {
                    NotificationService.enviarNotificacionInasistencia(a.getTelefono(), a.getNombres(), fecha, false);
                }
            }
            
            // Notificar Docentes
            // Notificar Docentes
List<Object> docentes = asisDao.obtenerInasistentes("D");
for(Object o : docentes) {
    Docente d = (Docente) o;
    if(d.getTelefono() != null && !d.getTelefono().isEmpty()) {
        // El cuarto parámetro 'true' activa el encabezado de RRHH y el texto de Docente
        NotificationService.enviarNotificacionInasistencia(d.getTelefono(), d.getNombres(), fecha, true);
    }
}
            JOptionPane.showMessageDialog(vista, "Proceso de notificaciones finalizado.");
        } else {
            JOptionPane.showMessageDialog(vista, "Ingreso cerrado. No se enviaron notificaciones.");
        }
    }
}
    private void manejarCerrarDia() {
        int confirm = JOptionPane.showConfirmDialog(vista, "¿Generar reportes Excel de la jornada?", "Cerrar Día", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            LocalDate hoy = LocalDate.now();
            String mes = hoy.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "ES")).toUpperCase();
            String anio = String.valueOf(hoy.getYear());
            String fechaHoja = hoy.toString();

            procesarExcelGeneral("Alumnos", "A", mes, anio, fechaHoja);
            procesarExcelGeneral("Docentes", "D", mes, anio, fechaHoja);
            
            JOptionPane.showMessageDialog(vista, "Reportes actualizados en Documentos.");
        }
    }

    private void procesarExcelGeneral(String tipo, String prefijo, String mes, String anio, String fechaHoja) {
        String carpetaNom = "ReportesExcel" + tipo;
        String archivoNom = prefijo + "_" + mes + "_" + anio + ".xlsx";
        File carpeta = new File(System.getProperty("user.home") + File.separator + "Documents" + File.separator + carpetaNom);
        if (!carpeta.exists()) carpeta.mkdirs();
        File archivo = new File(carpeta, archivoNom);

        Workbook wb;
        try {
            if (archivo.exists()) {
                FileInputStream fis = new FileInputStream(archivo);
                wb = new XSSFWorkbook(fis);
                fis.close();
            } else {
                wb = new XSSFWorkbook();
            }

            // Hoja Diaria
            if (wb.getSheet(fechaHoja) != null) wb.removeSheetAt(wb.getSheetIndex(fechaHoja));
            Sheet sDia = wb.createSheet(fechaHoja);
            llenarDatosHoja(sDia, tipo);

            // Hoja Reporte Final
            if (wb.getSheet("ReporteFinal") != null) wb.removeSheetAt(wb.getSheetIndex("ReporteFinal"));
            Sheet sFinal = wb.createSheet("ReporteFinal");
            llenarReporteFinal(sFinal, tipo, LocalDate.now().getMonthValue(), Integer.parseInt(anio));

            FileOutputStream fos = new FileOutputStream(archivo);
            wb.write(fos);
            fos.close();
            wb.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void llenarDatosHoja(Sheet sheet, String tipo) {
        String[] h = tipo.equals("Alumnos") 
            ? new String[]{"Nombres", "Apellidos", "DNI", "Grado", "Seccion", "Estado", "Ingreso", "Salida", "Minutos"}
            : new String[]{"Nombres", "Apellidos", "DNI", "Estado", "Ingreso", "Salida", "Minutos"};
        
        Row rH = sheet.createRow(0);
        for(int i=0; i<h.length; i++) rH.createCell(i).setCellValue(h[i]);

        List<Asistencia> lista = asisDao.listarAsistenciaHoy();
        int rowIdx = 1;
        for (Asistencia a : lista) {
            if (!a.getTipo().equals(tipo.substring(0, tipo.length()-1))) continue;
            Row r = sheet.createRow(rowIdx++);
            r.createCell(0).setCellValue(a.getNombres());
            r.createCell(1).setCellValue(a.getApellidos());
            r.createCell(2).setCellValue(a.getDni());
            int c = 3;
            if(tipo.equals("Alumnos")) {
                r.createCell(c++).setCellValue(a.getGrado());
                r.createCell(c++).setCellValue(a.getSeccion());
            }
            r.createCell(c++).setCellValue(a.getEstado());
            r.createCell(c++).setCellValue(a.getHoraIngreso());
            r.createCell(c++).setCellValue(a.getHoraSalida());
            r.createCell(c++).setCellValue(a.getMinutosTardanza());
        }
    }

    private void llenarReporteFinal(Sheet sheet, String tipo, int mes, int anio) {
        String[] h = tipo.equals("Alumnos")
            ? new String[]{"Nombres", "Apellidos", "DNI", "Grado", "Seccion", "Puntuales", "Tardanzas", "Faltas", "Total Minutos"}
            : new String[]{"Nombres", "Apellidos", "DNI", "Puntuales", "Tardanzas", "Faltas", "Total Minutos"};
        
        Row rH = sheet.createRow(0);
        for(int i=0; i<h.length; i++) rH.createCell(i).setCellValue(h[i]);

        try {
            ResultSet rs = asisDao.obtenerResumenMensual(tipo.substring(0,1), mes, anio);
            int rowIdx = 1;
            while(rs != null && rs.next()) {
                Row r = sheet.createRow(rowIdx++);
                r.createCell(0).setCellValue(rs.getString("Nombres"));
                r.createCell(1).setCellValue(rs.getString("Apellidos"));
                r.createCell(2).setCellValue(rs.getString("DNI"));
                int c = 3;
                if(tipo.equals("Alumnos")) {
                    r.createCell(c++).setCellValue(rs.getString("Grado"));
                    r.createCell(c++).setCellValue(rs.getString("Seccion"));
                }
                r.createCell(c++).setCellValue(rs.getInt("Puntuales"));
                r.createCell(c++).setCellValue(rs.getInt("Tardanzas"));
                r.createCell(c++).setCellValue(rs.getInt("Faltas"));
                r.createCell(c++).setCellValue(rs.getInt("TotalMinutos"));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // --- MÉTODOS DE CÁMARA Y TABLA (Se mantienen igual a tu versión anterior) ---
    private void abrirCamaraContinuo(String modo) {
        if (isScanning) return;
        try {
            webcam = Webcam.getDefault();
            webcam.setViewSize(WebcamResolution.VGA.getSize());

            WebcamPanel panelCamara = new WebcamPanel(webcam) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (mostrarPuntoVerde) {
                        Graphics2D g2 = (Graphics2D) g;
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(0, 255, 0, 100));
                        g2.fillOval(25, 25, 50, 50);
                        g2.setColor(Color.GREEN);
                        g2.fillOval(30, 30, 40, 40);
                        g2.setColor(Color.WHITE);
                        g2.setStroke(new BasicStroke(2));
                        g2.drawOval(30, 30, 40, 40);
                    }
                }
            };
            panelCamara.setFillArea(true);

            tablaEspejo = new JTable(vista.tableAsistencia.getModel());
            
            // --- CORRECCIÓN DE FUENTES (Uso de java.awt.Font explícito) ---
            tablaEspejo.setBackground(new Color(45, 45, 45));
            tablaEspejo.setForeground(Color.WHITE);
            tablaEspejo.setGridColor(new Color(80, 80, 80));
            tablaEspejo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
            tablaEspejo.setRowHeight(30);
            
            tablaEspejo.getTableHeader().setBackground(new Color(30, 30, 30));
            tablaEspejo.getTableHeader().setForeground(Color.WHITE);
            tablaEspejo.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
            tablaEspejo.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.WHITE));

            tablaEspejo.setShowVerticalLines(false);
            tablaEspejo.setSelectionBackground(new Color(70, 70, 70));

            JScrollPane scrollEspejo = new JScrollPane(tablaEspejo);
            scrollEspejo.getViewport().setBackground(new Color(45, 45, 45));
            scrollEspejo.setBorder(BorderFactory.createEmptyBorder());
            scrollEspejo.setPreferredSize(new java.awt.Dimension(500, 480));

            JFrame window = new JFrame("Planet School - " + modo);
            window.setLayout(new BorderLayout());
            window.getContentPane().setBackground(new Color(30, 30, 30));
            window.add(panelCamara, BorderLayout.CENTER);
            window.add(scrollEspejo, BorderLayout.EAST);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            window.setVisible(true);

            isScanning = true;

            new Thread(() -> {
                while (isScanning && window.isVisible()) {
                    try {
                        BufferedImage image = webcam.getImage();
                        if (image != null) {
                            LuminanceSource source = new BufferedImageLuminanceSource(image);
                            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
                            Result result = new MultiFormatReader().decode(bitmap);

                            if (result != null) {
                                String codigo = result.getText();
                                mostrarPuntoVerde = true;
                                Toolkit.getDefaultToolkit().beep();
                                panelCamara.repaint();

                                java.awt.EventQueue.invokeLater(() -> {
                                    if (modo.equals("INGRESO")) procesarIngreso(codigo);
                                    else procesarSalida(codigo);
                                });

                                new Thread(() -> {
                                    try {
                                        Thread.sleep(2000);
                                        mostrarPuntoVerde = false;
                                        panelCamara.repaint();
                                    } catch (Exception e) {}
                                }).start();

                                Thread.sleep(3500); 
                            }
                        }
                        Thread.sleep(100);
                    } catch (Exception ex) {}
                }
                isScanning = false;
                if (webcam != null) webcam.close();
            }).start();

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // Busca este método en tu AsistenteControlador.java y reemplázalo:
private void procesarIngreso(String codigo) {
    if (asisDao.verificarSiTieneEntrada(codigo)) return;
    
    try {
        LocalTime ahora = LocalTime.now();
        String horaProg = asisDao.obtenerHoraEntradaProgramada(codigo);
        LocalTime limite = LocalTime.parse(horaProg);
        
        String estado = ahora.isAfter(limite) ? "Tarde" : "Temprano";
        int minutos = ahora.isAfter(limite) ? (int) java.time.Duration.between(limite, ahora).toMinutes() : 0;
        
        if (asisDao.registrarEntrada(codigo, estado, minutos)) {
            listarTablaAsistencia();
            
            // Usamos una lógica genérica para obtener datos (Nombre y Teléfono)
            Alumno datos = asisDao.obtenerDatosNotificacion(codigo);
            if (datos != null && datos.getTelefono() != null) {
                String estadoMsj = estado.equals("Temprano") ? "Puntual" : "Tarde";
                String fecha = LocalDate.now().toString();
                String hora = ahora.toString().substring(0, 5);

                // CLAVE: Identificar tipo por el prefijo del código
                if (codigo.startsWith("D")) {
                    NotificationService.enviarNotificacionEntradaDocente(datos.getTelefono(), datos.getNombres(), hora, fecha, estadoMsj);
                } else {
                    NotificationService.enviarNotificacionEntrada(datos.getTelefono(), datos.getNombres(), hora, fecha, estadoMsj);
                }
            }
        }
    } catch (Exception e) {
        System.err.println("Error al procesar ingreso: " + e.getMessage());
    }
}

private void procesarSalida(String codigo) {
    if (asisDao.registrarSalida(codigo)) {
        listarTablaAsistencia();
        Alumno datos = asisDao.obtenerDatosNotificacion(codigo);
        
        if (datos != null && datos.getTelefono() != null) {
            String fecha = LocalDate.now().toString();
            String hora = LocalTime.now().toString().substring(0, 5);
            
            if (codigo.startsWith("D")) {
                NotificationService.enviarNotificacionSalidaDocente(datos.getTelefono(), datos.getNombres(), hora, fecha);
            } else {
                NotificationService.enviarNotificacionSalida(datos.getTelefono(), datos.getNombres(), hora, fecha);
            }
        }
    }
}
    private void listarTablaAsistencia() {
        List<Asistencia> lista = asisDao.listarAsistenciaHoy();
        DefaultTableModel modelo = (DefaultTableModel) vista.tableAsistencia.getModel();
        modelo.setRowCount(0);
        for (Asistencia a : lista) {
            modelo.addRow(new Object[]{a.getCodigo(), a.getTipo(), a.getNombres(), a.getApellidos(), a.getDni(), a.getHoraIngreso(), a.getHoraSalida()});
        }
    }

    private void bloquearIngresoActivarSalida() {
        vista.btnEscanearIngreso.setEnabled(false);
        vista.btnCerrarIngreso.setEnabled(false);
        vista.btnEscanearSalida.setEnabled(true);
    }
    
    public void navegar(int indiceTab, JButton botonPresionado) {
        vista.tabMenuAsis.setSelectedIndex(indiceTab);
        
        Color fondoLateral = new Color(240, 240, 240); 
        Color fondoSeleccion = new Color(70, 70, 70); 
        Color cianSisVision = new Color(0, 255, 255); 
        if (indiceTab == 2) {
        // Suponiendo que el JPanel contenedor en AsistenteVista se llama panelGraficos
        controlDash.renderizarTodo(vista.panelGraficos); 
    }
        JButton[] botonesMenu = { vista.btnControlAsis, vista.btnGraficosAsis };
        
        for (JButton btn : botonesMenu) {
            if (btn == botonPresionado) {
                btn.setBackground(fondoSeleccion);
                btn.setForeground(fondoLateral);
                btn.setBorder(BorderFactory.createMatteBorder(0, 5, 0, 0, cianSisVision));
            } else {
                btn.setForeground(new Color(0,0,0));
                btn.setBackground(fondoLateral);
                btn.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 0));
            }
        }
    }
}