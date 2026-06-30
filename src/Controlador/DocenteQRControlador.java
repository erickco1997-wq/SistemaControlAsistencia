package Controlador;

import Modelo.Docente;
import Modelo.DocenteDAO;
import Vista.AdministradorVista;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class DocenteQRControlador implements ActionListener {

    private AdministradorVista vista;
    private DocenteDAO dao;
    private String rutaFotoTemporal = "";
    private final String RUTA_CARNETS = System.getProperty("user.home") + File.separator + "Documents" + File.separator + "QR_Docentes";

    public DocenteQRControlador(AdministradorVista vista, DocenteDAO dao) {
        this.vista = vista;
        this.dao = dao;

        this.vista.btnGenerarQRDoc.addActionListener(this);
        this.vista.btnFotoDoc.addActionListener(this);
        this.vista.btnCarnetDoc.addActionListener(this);

        this.vista.tableDocentesQR.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = vista.tableDocentesQR.getSelectedRow();
                if (fila != -1) {
                    llenarCamposDesdeTabla(fila);
                    rutaFotoTemporal = "";
                    vista.lblPanelQRDoc.setIcon(null);
                }
            }
        });

        this.vista.tableDocentesQR_Resultados.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = vista.tableDocentesQR_Resultados.getSelectedRow();
                if (fila != -1) {
                    llenarCamposDesdeResultados(fila);
                }
            }
        });

        listarTablaSuperior();
        actualizarTablaInferior();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btnGenerarQRDoc) {
            actualizarVistaPrevia();
        } else if (e.getSource() == vista.btnFotoDoc) {
            cargarFoto();
        } else if (e.getSource() == vista.btnCarnetDoc) {
            guardarCarnet();
        }
    }

    private void cargarFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg", "png", "jpeg"));
        if (fc.showOpenDialog(vista) == JFileChooser.APPROVE_OPTION) {
            rutaFotoTemporal = fc.getSelectedFile().getAbsolutePath();
            actualizarVistaPrevia();
        }
    }

    private void guardarCarnet() {
        String codigo = obtenerCodigoSeleccionado();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Seleccione un docente.");
            return;
        }
        try {
            File folder = new File(RUTA_CARNETS);
            if (!folder.exists()) folder.mkdirs();

            BufferedImage[] caras = dibujarCarnet(codigo);
            ImageIO.write(caras[0], "png", new File(folder, codigo + "_FRENTE.png"));
            ImageIO.write(caras[1], "png", new File(folder, codigo + "_DORSO.png"));

            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(folder);

            JOptionPane.showMessageDialog(null, "Carnet de Docente generado con éxito en:\n" + RUTA_CARNETS);
            actualizarTablaInferior();
            limpiarCampos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // ── código pasa a AMBAS caras ─────────────────────────────────────
    private BufferedImage[] dibujarCarnet(String codigo) throws Exception {
        return new BufferedImage[]{ dibujarFrenteDocente(codigo), dibujarDorsoDocente(codigo) };
    }

    private void actualizarVistaPrevia() {
        String codigo = obtenerCodigoSeleccionado();
        if (codigo.isEmpty()) return;
        try {
            BufferedImage[] caras = dibujarCarnet(codigo);
            Image dimg = caras[0].getScaledInstance(
                    vista.lblPanelQRDoc.getWidth(),
                    vista.lblPanelQRDoc.getHeight(),
                    Image.SCALE_SMOOTH);
            vista.lblPanelQRDoc.setIcon(new ImageIcon(dimg));
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ─────────────────────────────────────────────────────────────────
    // CARA FRENTE  — recibe código para consultar especialidad del DAO
    // ─────────────────────────────────────────────────────────────────
    private BufferedImage dibujarFrenteDocente(String codigo) throws Exception {
        int ancho = 638, alto = 1016;
        BufferedImage bi = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bi.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,     RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,         RenderingHints.VALUE_RENDER_QUALITY);

        Color verdeDocente = new Color(0, 128, 60);
        Color azulOscuro   = new Color(0, 51, 102);
        Color azulMedio    = new Color(0, 102, 179);

        // ── 1. Fondo blanco con esquinas redondeadas ──────────────────
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, ancho, alto, 60, 60);

        // ── 2. Marca de agua ──────────────────────────────────────────
        
        

        // ── 3. Header "= DOCENTE =" ───────────────────────────────────
        g2.setColor(verdeDocente);
        g2.setFont(new Font("Arial", Font.BOLD, 48));
        FontMetrics fm = g2.getFontMetrics();
        String titulo = "= DOCENTE =";
        int xTitulo = (ancho - fm.stringWidth(titulo)) / 2;
        g2.drawString(titulo, xTitulo, 65);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(30, 50, xTitulo - 15, 50);
        g2.drawLine(xTitulo + fm.stringWidth(titulo) + 15, 50, ancho - 30, 50);

        // ── 4. Foto de perfil ─────────────────────────────────────────
        int tamFoto = 230;
        int xFoto   = (ancho - tamFoto) / 2;
        int yFoto   = 100;
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fillRoundRect(xFoto + 5, yFoto + 5, tamFoto, tamFoto, 18, 18);
        g2.setColor(verdeDocente);
        g2.setStroke(new BasicStroke(5));
        g2.drawRoundRect(xFoto - 3, yFoto - 3, tamFoto + 6, tamFoto + 6, 20, 20);
        if (!rutaFotoTemporal.isEmpty()) {
            Image foto = new ImageIcon(rutaFotoTemporal).getImage();
            Shape clip = new java.awt.geom.RoundRectangle2D.Float(xFoto, yFoto, tamFoto, tamFoto, 16, 16);
            g2.setClip(clip);
            g2.drawImage(foto, xFoto, yFoto, tamFoto, tamFoto, null);
            g2.setClip(null);
        } else {
            g2.setColor(new Color(210, 230, 215));
            g2.fillRoundRect(xFoto, yFoto, tamFoto, tamFoto, 16, 16);
            g2.setColor(new Color(140, 180, 150));
            g2.fillOval(xFoto + 80, yFoto + 30, 70, 70);
            g2.fillRoundRect(xFoto + 60, yFoto + 110, 110, 90, 40, 40);
        }

        // ── 5. Logo Planet School ─────────────────────────────────────
        int yLogo = 365+10;
        try {
            Image logo = ImageIO.read(getClass().getResourceAsStream("/Imagenes/logo_planet.png"));
            g2.drawImage(logo, (ancho - 400) / 2, yLogo, 400, 200, null);
        } catch (Exception e) {
            g2.setColor(new Color(80, 160, 50));
            g2.setFont(new Font("Arial", Font.BOLD, 38));
            g2.drawString("Planet", 140, yLogo + 55);
            g2.setColor(azulMedio);
            g2.drawString("School", 290, yLogo + 55);
        }

        // Separador fino debajo del logo
        g2.setColor(new Color(200, 220, 205));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(80, yLogo + 160, ancho - 80, yLogo + 160);

        // ── 6. Apellidos ──────────────────────────────────────────────
        g2.setColor(azulOscuro);
        g2.setFont(new Font("Arial", Font.BOLD, 44));
        String apellidos = vista.txtApellidoDocQR.getText().toUpperCase();
        while (g2.getFontMetrics().stringWidth(apellidos) > ancho - 40 && g2.getFont().getSize() > 22) {
            g2.setFont(g2.getFont().deriveFont((float)(g2.getFont().getSize() - 2)));
        }
        g2.drawString(apellidos, (ancho - g2.getFontMetrics().stringWidth(apellidos)) / 2, yLogo + + 168 + 82+25);

        // ── 7. Nombres ────────────────────────────────────────────────
        g2.setColor(new Color(40, 40, 40));
        g2.setFont(new Font("Arial", Font.PLAIN, 38));
        String nombres = vista.txtNombreDocQR.getText();
        while (g2.getFontMetrics().stringWidth(nombres) > ancho - 40 && g2.getFont().getSize() > 18) {
            g2.setFont(g2.getFont().deriveFont((float)(g2.getFont().getSize() - 2)));
        }
        g2.drawString(nombres, (ancho - g2.getFontMetrics().stringWidth(nombres)) / 2, yLogo + 210 + 82+35);

        // ── 8. DNI ────────────────────────────────────────────────────
        g2.setColor(new Color(60, 60, 60));
        g2.setFont(new Font("Arial", Font.BOLD, 32));
        String dni = "DNI: " + vista.txtDniDocQR.getText();
        g2.drawString(dni, (ancho - g2.getFontMetrics().stringWidth(dni)) / 2, yLogo + 252 + 82+45);

        // ── 9. Especialidad desde el DAO (badge verde debajo del DNI) ─
        String especialidad = "";
        Docente docente = dao.buscarPorCodigo(codigo);
        if (docente != null && docente.getEspecialidad() != null) {
            especialidad = docente.getEspecialidad().trim();
        }
        if (!especialidad.isEmpty()) {
            g2.setFont(new Font("Arial", Font.BOLD, 30));
            fm = g2.getFontMetrics();
            int badgeW = fm.stringWidth(especialidad) + 50;
            int badgeH = 38;
            int xBadge = (ancho - badgeW) / 2;
            int yBadge = yLogo + 268+82+50;
            g2.setColor(verdeDocente);
            g2.fillRoundRect(xBadge, yBadge, badgeW, badgeH, badgeH, badgeH);
            g2.setColor(Color.WHITE);
            g2.drawString(especialidad,
                    xBadge + (badgeW - fm.stringWidth(especialidad)) / 2,
                    yBadge + (badgeH + fm.getAscent() - fm.getDescent()) / 2);
        }

        // ── 10. Pie de página FRENTE ──────────────────────────────────
        try {
            Image piePagina = ImageIO.read(getClass().getResourceAsStream("/Imagenes/pie-pagina.png"));
            int pieAlto = 160;
            int yPie    = alto - pieAlto;
            Shape clipPie = new java.awt.geom.RoundRectangle2D.Float(0, yPie, ancho, pieAlto, 0, 0);
            g2.setClip(clipPie);
            g2.drawImage(piePagina, 0, yPie, ancho, pieAlto, null);
            g2.setClip(null);
        } catch (Exception e) {
            dibujarFranjaFallback(g2, ancho, alto, azulOscuro, azulMedio, new Color(80, 160, 50));
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Serif", Font.BOLD | Font.ITALIC, 24));
            String frase = "¡¡El futuro es brillante!!";
            g2.drawString(frase, (ancho - g2.getFontMetrics().stringWidth(frase)) / 2, alto - 28);
        }

        g2.dispose();
        return bi;
    }

    // ─────────────────────────────────────────────────────────────────
    // CARA DORSO
    // ─────────────────────────────────────────────────────────────────
    private BufferedImage dibujarDorsoDocente(String codigo) throws Exception {
        int ancho = 638, alto = 1016;
        BufferedImage bi = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bi.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,     RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,         RenderingHints.VALUE_RENDER_QUALITY);

        Color verdeDocente = new Color(0, 128, 60);
        Color azulOscuro   = new Color(0, 51, 102);
        Color azulMedio    = new Color(0, 102, 179);
        Color fondoDorso   = new Color(210, 235, 218);

        // ── 1. Fondo verde claro con esquinas redondeadas ─────────────
        g2.setColor(fondoDorso);
        g2.fillRoundRect(0, 0, ancho, alto, 60, 60);

        // ── 2. Formas diagonales decorativas ──────────────────────────
        g2.setColor(new Color(170, 215, 185, 120));
        java.awt.geom.GeneralPath forma1 = new java.awt.geom.GeneralPath();
        forma1.moveTo(0,           alto * 0.35);
        forma1.lineTo(ancho * 0.6, alto * 0.15);
        forma1.lineTo(ancho * 0.7, alto * 0.45);
        forma1.lineTo(0,           alto * 0.60);
        forma1.closePath();
        g2.fill(forma1);

        java.awt.geom.GeneralPath forma2 = new java.awt.geom.GeneralPath();
        forma2.moveTo(ancho * 0.3, alto * 0.55);
        forma2.lineTo(ancho,       alto * 0.40);
        forma2.lineTo(ancho,       alto * 0.75);
        forma2.lineTo(ancho * 0.2, alto * 0.80);
        forma2.closePath();
        g2.fill(forma2);

        // ── 3. Título institucional ────────────────────────────────────
        int yTexto = 80;
        g2.setColor(verdeDocente);
        g2.setFont(new Font("Serif", Font.BOLD, 38));
        String linea1 = "Planet School 2026:";
        g2.drawString(linea1, (ancho - g2.getFontMetrics().stringWidth(linea1)) / 2, yTexto);
        g2.setColor(azulOscuro);
        g2.setFont(new Font("Serif", Font.BOLD, 32));
        String linea2 = "Conectando Mentes,";
        String linea3 = "Creando Futuros.";
        g2.drawString(linea2, (ancho - g2.getFontMetrics().stringWidth(linea2)) / 2, yTexto + 48);
        g2.drawString(linea3, (ancho - g2.getFontMetrics().stringWidth(linea3)) / 2, yTexto + 92);

        // ── 4. QR con fondo blanco redondeado ─────────────────────────
        int tamQR = 300;
        int xQR   = (ancho - tamQR) / 2;
        int yQR   = 200;
        int padding  = 16; 
        int bordeW   = 4;
        int totalBox = tamQR + (padding * 2);
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fillRoundRect(xQR + 6, yQR + 6, tamQR + 30, tamQR + 30, 24, 24);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(xQR - 5, yQR - 5, tamQR + 40, tamQR + 40, 22, 22);
        QRCodeWriter qrWriter = new QRCodeWriter();
        BitMatrix matrix = qrWriter.encode(codigo, BarcodeFormat.QR_CODE, tamQR, tamQR);
        BufferedImage qrImg = MatrixToImageWriter.toBufferedImage(matrix);
        g2.drawImage(qrImg, xQR + 15, yQR + 15, tamQR, tamQR, null);
        g2.setColor(verdeDocente);           // <-- cambia a verdeDocente en DocenteQRControlador
        g2.setStroke(new BasicStroke(bordeW));
        g2.drawRoundRect(
        xQR + bordeW / 2,
        yQR + bordeW / 2,
        totalBox - bordeW,
        totalBox - bordeW,
        16, 16
    );

        // ── 5. Cápsula Especialidad desde el DAO ──────────────────────
        int yCapsulas = yQR + tamQR + 55;
        String especialidad = "";
        Docente docente = dao.buscarPorCodigo(codigo);
        if (docente != null && docente.getEspecialidad() != null) {
            especialidad = docente.getEspecialidad().trim();
        }
        if (!especialidad.isEmpty()) {
            String textoEsp = "Especialidad: " + especialidad;
            g2.setFont(new Font("Arial", Font.BOLD, 20));
            FontMetrics fm = g2.getFontMetrics();
            int capW = Math.max(260, fm.stringWidth(textoEsp) + 50);
            dibujarCapsulaDocente(g2, textoEsp, (ancho - capW) / 2, yCapsulas, capW, 44, verdeDocente);
        }

        // ── 6. Texto contacto en cursiva ──────────────────────────────
        int yContacto = yCapsulas + 75;
        g2.setColor(new Color(30, 70, 40));
        g2.setFont(new Font("Serif", Font.ITALIC, 24));
        String msg1 = "En caso de encontrar el carnet";
        String msg2 = "comunicarse al:";
        g2.drawString(msg1, (ancho - g2.getFontMetrics().stringWidth(msg1)) / 2, yContacto);
        g2.drawString(msg2, (ancho - g2.getFontMetrics().stringWidth(msg2)) / 2, yContacto + 36);

        // ── 7. Teléfono del docente desde la vista ────────────────────
        String telefono = vista.txtTelefonoDocQR.getText().trim();
        if (telefono.isEmpty()) telefono = "—";
        g2.setColor(verdeDocente);
        g2.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 44));
        while (g2.getFontMetrics().stringWidth(telefono) > ancho - 60 && g2.getFont().getSize() > 28) {
            g2.setFont(g2.getFont().deriveFont((float)(g2.getFont().getSize() - 2)));
        }
        g2.drawString(telefono, (ancho - g2.getFontMetrics().stringWidth(telefono)) / 2, yContacto + 100);

        // Etiqueta bajo el teléfono
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.setColor(new Color(50, 90, 60));
        String etiqueta = "DOCENTE - PLANET SCHOOL";
        g2.drawString(etiqueta, (ancho - g2.getFontMetrics().stringWidth(etiqueta)) / 2, yContacto + 136);

        // Línea separadora
        g2.setColor(new Color(0, 100, 50, 100));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(120, yContacto + 150, ancho - 120, yContacto + 150);

        // ── 8. Pie de página DORSO ────────────────────────────────────
        try {
            Image piePaginaBack = ImageIO.read(getClass().getResourceAsStream("/Imagenes/pie-pagina-back.png"));
            int pieAlto = 180;
            int yPie    = alto - pieAlto;
            Shape clipPie = new java.awt.geom.RoundRectangle2D.Float(0, yPie, ancho, pieAlto, 0, 0);
            g2.setClip(clipPie);
            g2.drawImage(piePaginaBack, 0, yPie, ancho, pieAlto, null);
            g2.setClip(null);
        } catch (Exception e) {
            dibujarFranjaFallback(g2, ancho, alto, azulOscuro, azulMedio, new Color(80, 160, 50));
        }

        g2.dispose();
        return bi;
    }

    // ─────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────

    private void dibujarCapsulaDocente(Graphics2D g2, String texto,
                                        int x, int y, int w, int h, Color color) {
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(x, y, w, h, h, h);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x, y, w, h, h, h);
        g2.setFont(new Font("Arial", Font.BOLD, 20));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(color);
        g2.drawString(texto,
                x + (w - fm.stringWidth(texto)) / 2,
                y + (h + fm.getAscent() - fm.getDescent()) / 2);
    }

    private void dibujarFranjaFallback(Graphics2D g2, int ancho, int alto,
                                        Color azulOscuro, Color azulMedio, Color verde) {
        g2.setColor(verde);
        g2.fillPolygon(new int[]{0, ancho, ancho, 0},
                       new int[]{alto - 120, alto - 170, alto, alto}, 4);
        g2.setColor(azulMedio);
        g2.fillPolygon(new int[]{0, ancho, ancho, 0},
                       new int[]{alto - 90, alto - 130, alto, alto}, 4);
        g2.setColor(azulOscuro);
        g2.fillPolygon(new int[]{0, ancho, ancho, 0},
                       new int[]{alto - 60, alto - 90, alto, alto}, 4);
    }

    // ─────────────────────────────────────────────────────────────────
    // TABLAS Y CAMPOS
    // ─────────────────────────────────────────────────────────────────

    public void listarTablaSuperior() {
        List<Docente> lista = dao.listar("");
        DefaultTableModel model = (DefaultTableModel) vista.tableDocentesQR.getModel();
        model.setRowCount(0);
        for (Docente d : lista) {
            Object[] ob = {d.getCodigo(), d.getNombres(), d.getApellidos(), d.getDni(), d.getTelefono()};
            model.addRow(ob);
        }
    }

    public void actualizarTablaInferior() {
        File folder = new File(RUTA_CARNETS);
        DefaultTableModel model = (DefaultTableModel) vista.tableDocentesQR_Resultados.getModel();
        model.setRowCount(0);
        if (folder.exists() && folder.isDirectory()) {
            // Solo _FRENTE.png para no duplicar filas
            File[] archivos = folder.listFiles((dir, name) ->
                    name.toLowerCase().endsWith("_frente.png"));
            if (archivos != null) {
                for (File f : archivos) {
                    String cod = f.getName()
                            .replace("_FRENTE.png", "")
                            .replace("_frente.png", "");
                    Docente d = dao.buscarPorCodigo(cod);
                    if (d != null) {
                        Object[] ob = {d.getApellidos(), d.getNombres(), d.getDni(), d.getCodigo()};
                        model.addRow(ob);
                    }
                }
            }
        }
    }

    // Alias para compatibilidad con GlobalReloadControlador
    public void listarTablaInferior() { actualizarTablaInferior(); }

    private String obtenerCodigoSeleccionado() {
        int fSup = vista.tableDocentesQR.getSelectedRow();
        int fInf = vista.tableDocentesQR_Resultados.getSelectedRow();
        if (fInf != -1) return vista.tableDocentesQR_Resultados.getValueAt(fInf, 3).toString();
        if (fSup != -1) return vista.tableDocentesQR.getValueAt(fSup, 0).toString();
        return "";
    }

    private void llenarCamposDesdeTabla(int fila) {
        vista.txtNombreDocQR.setText(vista.tableDocentesQR.getValueAt(fila, 1).toString());
        vista.txtApellidoDocQR.setText(vista.tableDocentesQR.getValueAt(fila, 2).toString());
        vista.txtDniDocQR.setText(vista.tableDocentesQR.getValueAt(fila, 3).toString());
        vista.txtTelefonoDocQR.setText(vista.tableDocentesQR.getValueAt(fila, 4).toString());
    }

    private void llenarCamposDesdeResultados(int fila) {
        vista.txtApellidoDocQR.setText(vista.tableDocentesQR_Resultados.getValueAt(fila, 0).toString());
        vista.txtNombreDocQR.setText(vista.tableDocentesQR_Resultados.getValueAt(fila, 1).toString());
        vista.txtDniDocQR.setText(vista.tableDocentesQR_Resultados.getValueAt(fila, 2).toString());
        // Recuperar teléfono desde el DAO (no está en la tabla inferior)
        String cod = vista.tableDocentesQR_Resultados.getValueAt(fila, 3).toString();
        Docente d = dao.buscarPorCodigo(cod);
        if (d != null && d.getTelefono() != null) {
            vista.txtTelefonoDocQR.setText(d.getTelefono());
        }
        vista.tableDocentesQR.clearSelection();
    }

    private void limpiarCampos() {
        vista.txtNombreDocQR.setText("");
        vista.txtApellidoDocQR.setText("");
        vista.txtDniDocQR.setText("");
        vista.txtTelefonoDocQR.setText("");
        vista.lblPanelQRDoc.setIcon(null);
        rutaFotoTemporal = "";
        vista.tableDocentesQR.clearSelection();
        vista.tableDocentesQR_Resultados.clearSelection();
    }
}