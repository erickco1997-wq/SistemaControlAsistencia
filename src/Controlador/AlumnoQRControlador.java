package Controlador;

import Modelo.Alumno;
import Modelo.AlumnoDAO;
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

public class AlumnoQRControlador implements ActionListener {

    private AdministradorVista vista;
    private AlumnoDAO dao;
    private String rutaFotoTemporal = "";
    private String telefonoAlumno = "";
    private final String RUTA_CARNETS = System.getProperty("user.home") + File.separator + "Documents" + File.separator + "QR_Alumnos";

    public AlumnoQRControlador(AdministradorVista vista, AlumnoDAO dao) {
        this.vista = vista;
        this.dao = dao;

        this.vista.btnGenerarQRAlu.addActionListener(this);
        this.vista.btnFotoAlu.addActionListener(this);
        this.vista.btnCarnetAlu.addActionListener(this);

        this.vista.tableAlumnosQR.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = vista.tableAlumnosQR.getSelectedRow();
                if (fila != -1) {
                    llenarCamposDesdeTabla(vista.tableAlumnosQR, fila);
                    rutaFotoTemporal = "";
                }
            }
        });

        this.vista.tableAlumnosQR_Resultados.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = vista.tableAlumnosQR_Resultados.getSelectedRow();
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
        if (e.getSource() == vista.btnGenerarQRAlu) {
            accionPrevisualizar();
        } else if (e.getSource() == vista.btnFotoAlu) {
            accionCargarFoto();
        } else if (e.getSource() == vista.btnCarnetAlu) {
            accionGuardarCarnet();
        }
    }

    private void accionPrevisualizar() {
        if (vista.txtDniAluQR.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Seleccione un alumno.");
            return;
        }
        actualizarVistaPrevia();
    }

    private void accionCargarFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes", "jpg", "png", "jpeg"));
        if (fc.showOpenDialog(vista) == JFileChooser.APPROVE_OPTION) {
            rutaFotoTemporal = fc.getSelectedFile().getAbsolutePath();
            actualizarVistaPrevia();
        }
    }

    private void accionGuardarCarnet() {
        String codigo = obtenerCodigoSeleccionado();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No hay un alumno seleccionado.");
            return;
        }
        try {
            File folder = new File(RUTA_CARNETS);
            if (!folder.exists()) folder.mkdirs();

            BufferedImage[] caras = dibujarCarnet(codigo);
            ImageIO.write(caras[0], "png", new File(folder, codigo + "_FRENTE.png"));
            ImageIO.write(caras[1], "png", new File(folder, codigo + "_DORSO.png"));

            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(folder);

            JOptionPane.showMessageDialog(null, "Carnet generado con éxito en:\n" + RUTA_CARNETS);
            actualizarTablaInferior();
            limpiarTodo();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private BufferedImage[] dibujarCarnet(String codigo) throws Exception {
        return new BufferedImage[]{dibujarFrente(), dibujarDorso(codigo)};
    }

    // ── Helper: procesa la imagen eliminando el fondo oscuro ──────────
    private BufferedImage cargarMarcaAgua() {
        try {
            BufferedImage original = ImageIO.read(
                    getClass().getResourceAsStream("/Imagenes/marca_agua.png"));
            int w = original.getWidth();
            int h = original.getHeight();
            BufferedImage resultado = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            for (int x = 0; x < w; x++) {
                for (int y = 0; y < h; y++) {
                    int pixel  = original.getRGB(x, y);
                    int r      = (pixel >> 16) & 0xFF;
                    int g      = (pixel >> 8)  & 0xFF;
                    int b      =  pixel        & 0xFF;
                    int brillo = (r + g + b) / 3;
                    if (brillo < 80) {
                        resultado.setRGB(x, y, 0x00000000); // fondo oscuro → transparente
                    } else {
                        // Gris claro con alpha bajo → efecto marca de agua
                        resultado.setRGB(x, y, (35 << 24) | (180 << 16) | (180 << 8) | 180);
                    }
                }
            }
            return resultado;
        } catch (Exception e) {
            return null;
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // CARA FRENTE
    // ─────────────────────────────────────────────────────────────────
    private BufferedImage dibujarFrente() throws Exception {
        int ancho = 638, alto = 1016;
        BufferedImage bi = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bi.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,     RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,         RenderingHints.VALUE_RENDER_QUALITY);

        Color azulOscuro = new Color(0,  51, 102);
        Color azulMedio  = new Color(0, 102, 179);

        // ── 1. Fondo blanco con esquinas redondeadas ──────────────────
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, ancho, alto, 60, 60);

        // ── 2. Marca de agua SOBRE el fondo blanco, debajo del resto ──
        // CLAVE: se dibuja aquí, después del fondo blanco y ANTES de
        // cualquier otro elemento, para que quede en la capa más profunda visible.
        BufferedImage marcaAgua = cargarMarcaAgua();
        if (marcaAgua != null) {
            int mw = 480, mh = (int)(480 * (1288.0 / 816.0)); // ~755px, proporción original
            int xMarca = (ancho - mw) / 2;
            int yMarca = (alto  - mh) / 2 - 80;
            g2.drawImage(marcaAgua, xMarca, yMarca, mw, mh, null);
        }

        // ── 3. Header "= ALUMNO =" ────────────────────────────────────
        g2.setColor(new Color(123, 122, 120));
        g2.setFont(new Font("Arial", Font.BOLD, 48));
        FontMetrics fm = g2.getFontMetrics();
        String titulo = "= ALUMNO =";
        int xTitulo = (ancho - fm.stringWidth(titulo)) / 2;
        g2.drawString(titulo, xTitulo, 65);
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawLine(30, 50, xTitulo - 15, 50);
        g2.drawLine(xTitulo + fm.stringWidth(titulo) + 15, 50, ancho - 30, 50);

        // ── 4. Foto de perfil ─────────────────────────────────────────
        int tamFoto = 230;
        int xFoto   = (ancho - tamFoto) / 2;
        int yFoto   = 110;
        
        if (!rutaFotoTemporal.isEmpty()) {
    Image fotoOriginal = new ImageIcon(rutaFotoTemporal).getImage();
    int imgW = fotoOriginal.getWidth(null);
    int imgH = fotoOriginal.getHeight(null);

    // Altura fija del contenedor, ancho proporcional
    int destH = tamFoto + 5;
    double scale = (double) destH / imgH;
    int destW = (int)(imgW * scale);   // ancho calculado proporcionalmente

    // Centrar horizontalmente en el espacio original
    int xFotoAjustado = (ancho - destW) / 2;

    // Borde y sombra con el nuevo ancho
    g2.setColor(new Color(0, 0, 0, 40));
    g2.fillRoundRect(xFotoAjustado + 5, yFoto + 5, destW, destH, 18, 18);
    g2.setColor(azulMedio);
    g2.setStroke(new BasicStroke(5));
    g2.drawRoundRect(xFotoAjustado - 3, yFoto - 3, destW + 6, destH + 6, 20, 20);

    Shape clip = new java.awt.geom.RoundRectangle2D.Float(xFotoAjustado, yFoto, destW, destH, 16, 16);
    g2.setClip(clip);
    g2.drawImage(fotoOriginal, xFotoAjustado, yFoto, destW, destH, null);
    g2.setClip(null);
}else {
            g2.setColor(new Color(210, 220, 230));
            g2.fillRoundRect(xFoto, yFoto, tamFoto, tamFoto + 5, 16, 16);
            g2.setColor(new Color(150, 170, 190));
            g2.fillOval(xFoto + 80, yFoto + 30,  70, 70);
            g2.fillRoundRect(xFoto + 60, yFoto + 110, 110, 90, 40, 40);
        }

        // ── 5. Logo Planet School ─────────────────────────────────────
        int yLogo = 365+20;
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
        g2.setColor(new Color(200, 210, 220));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(80, yLogo + 200, ancho - 80, yLogo + 200);

        // ── 6. Apellidos ──────────────────────────────────────────────
        g2.setColor(new Color(20, 54, 82));
        g2.setFont(new Font("Arial", Font.BOLD, 44));
        String apellidos = vista.txtApellidoAluQR.getText().toUpperCase();
        while (g2.getFontMetrics().stringWidth(apellidos) > ancho - 40 && g2.getFont().getSize() > 24) {
            g2.setFont(g2.getFont().deriveFont((float)(g2.getFont().getSize() - 2)));
        }
        g2.drawString(apellidos, (ancho - g2.getFontMetrics().stringWidth(apellidos)) / 2, yLogo + 168 + 82+25);

        // ── 7. Nombres ────────────────────────────────────────────────
        g2.setColor(new Color(30, 47, 63));
        g2.setFont(new Font("Arial", Font.PLAIN, 34));
        String nombres = vista.txtNombreAluQR.getText();
        while (g2.getFontMetrics().stringWidth(nombres) > ancho - 40 && g2.getFont().getSize() > 20) {
            g2.setFont(g2.getFont().deriveFont((float)(g2.getFont().getSize() - 2)));
        }
        g2.drawString(nombres, (ancho - g2.getFontMetrics().stringWidth(nombres)) / 2, yLogo + 210 + 82+35);

        // ── 8. DNI ────────────────────────────────────────────────────
        g2.setColor(new Color(30, 47, 63));
        g2.setFont(new Font("Arial", Font.BOLD, 32));
        String dni = "DNI: " + vista.txtDniAluQR.getText();
        g2.drawString(dni, (ancho - g2.getFontMetrics().stringWidth(dni)) / 2, yLogo + 252 + 82+50);

        // ── 9. Pie de página FRENTE ───────────────────────────────────
        try {
            Image piePagina = ImageIO.read(getClass().getResourceAsStream("/Imagenes/pie-pagina.png"));
            int pieAlto = 160;
            int yPie    = alto - pieAlto;
            Shape clipPie = new java.awt.geom.RoundRectangle2D.Float(0, yPie, ancho, pieAlto, 0, 0);
            g2.setClip(clipPie);
            g2.drawImage(piePagina, 0, yPie, ancho, pieAlto, null);
            g2.setClip(null);
        } catch (Exception e) {
            dibujarFranjaInferior(g2, ancho, alto, azulOscuro, azulMedio, new Color(80, 160, 50));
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
    private BufferedImage dibujarDorso(String codigo) throws Exception {
        int ancho = 638, alto = 1016;
        BufferedImage bi = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bi.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,     RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,         RenderingHints.VALUE_RENDER_QUALITY);

        Color azulOscuro = new Color(0,  51, 102);
        Color azulMedio  = new Color(0, 102, 179);
        Color fondoDorso = new Color(210, 220, 235);

        // ── 1. Fondo gris-azulado con esquinas redondeadas ────────────
        g2.setColor(fondoDorso);
        g2.fillRoundRect(0, 0, ancho, alto, 60, 60);

        // ── 2. Marca de agua SOBRE el fondo, debajo del resto ─────────
        BufferedImage marcaAgua = cargarMarcaAgua();
        if (marcaAgua != null) {
            int mw = 480, mh = (int)(480 * (1288.0 / 816.0));
            int xMarca = (ancho - mw) / 2;
            int yMarca = (alto  - mh) / 2 - 80;
            g2.drawImage(marcaAgua, xMarca, yMarca, mw, mh, null);
        }

        // ── 3. Formas diagonales decorativas ──────────────────────────
        g2.setColor(new Color(180, 200, 220, 120));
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

        // ── 4. Título institucional ────────────────────────────────────
        int yTexto = 80;
        g2.setColor(new Color(25,58,67));
        g2.setFont(new Font("Serif", Font.BOLD, 38));
        String linea1 = "Planet School 2026:";
        g2.drawString(linea1, (ancho - g2.getFontMetrics().stringWidth(linea1)) / 2, yTexto);
        g2.setFont(new Font("Serif", Font.BOLD, 36));
        String linea2 = "Conectando Mentes,";
        String linea3 = "Creando Futuros.";
        g2.drawString(linea2, (ancho - g2.getFontMetrics().stringWidth(linea2)) / 2, yTexto + 48);
        g2.drawString(linea3, (ancho - g2.getFontMetrics().stringWidth(linea3)) / 2, yTexto + 92);

        // =====================================================================
 
    // ── QR con encaje perfecto y borde ────────────────────────────────
    int tamQR    = 300;   // tamaño del QR en píxeles
    int padding  = 16;    // espacio blanco interno entre borde y módulos QR
    int bordeW   = 4;     // grosor del borde exterior
    int totalBox = tamQR + (padding * 2);  // 332px — tamaño total del recuadro
 
    int xQR = (ancho - totalBox) / 2;
    int yQR = 200;
 
    // Sombra suave detrás del recuadro
    g2.setColor(new Color(0, 0, 0, 30));
    g2.fillRoundRect(xQR + 5, yQR + 5, totalBox, totalBox, 20, 20);
 
    // Fondo blanco del recuadro (área total incluyendo padding)
    g2.setColor(Color.WHITE);
    g2.fillRoundRect(xQR, yQR, totalBox, totalBox, 18, 18);
 
    // Borde exterior (azul oscuro para alumno / verde para docente)
    g2.setColor(azulOscuro);           // <-- cambia a verdeDocente en DocenteQRControlador
    g2.setStroke(new BasicStroke(bordeW));
    g2.drawRoundRect(
        xQR + bordeW / 2,
        yQR + bordeW / 2,
        totalBox - bordeW,
        totalBox - bordeW,
        16, 16
    );
 
    // Generar QR exactamente del tamaño interno (sin padding propio de la librería)
    QRCodeWriter qrWriter = new QRCodeWriter();
    BitMatrix matrix = qrWriter.encode(codigo, BarcodeFormat.QR_CODE, tamQR, tamQR);
    BufferedImage qrImg = MatrixToImageWriter.toBufferedImage(matrix);
 
    // Dibujar QR dentro del recuadro, respetando el padding
    g2.drawImage(qrImg, xQR + padding, yQR + padding, tamQR, tamQR, null);

        // ── 6. Cápsulas Grado y Sección ───────────────────────────────
        int yCapsulas = yQR + tamQR + 60;
        String grado   = "Grado: " + vista.txtGradoAluQR.getText();
        String seccion = "Sección: Única";
        dibujarCapsula(g2, grado,   ancho / 2 - 180, yCapsulas, 160, 44, azulOscuro);
        dibujarCapsula(g2, seccion, ancho / 2 + 20,  yCapsulas, 170, 44, azulOscuro);

        // ── 7. Texto contacto en cursiva ──────────────────────────────
        int yContacto = yCapsulas + 80;
        g2.setColor(new Color(50, 60, 80));
        g2.setFont(new Font("Serif", Font.ITALIC, 24));
        String msg1 = "En caso de encontrar el carnet";
        String msg2 = "comunicarse al:";
        g2.drawString(msg1, (ancho - g2.getFontMetrics().stringWidth(msg1)) / 2, yContacto);
        g2.drawString(msg2, (ancho - g2.getFontMetrics().stringWidth(msg2)) / 2, yContacto + 36);

        // ── 8. Teléfono ───────────────────────────────────────────────
        g2.setColor(azulOscuro);
        g2.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 46));
        String tel = "+51 "+telefonoAlumno;
        g2.drawString(tel, (ancho - g2.getFontMetrics().stringWidth(tel)) / 2, yContacto + 100);

        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.setColor(new Color(80, 90, 110));
        String padreLabel = "PADRE / MADRE DE FAMILIA";
        g2.drawString(padreLabel, (ancho - g2.getFontMetrics().stringWidth(padreLabel)) / 2, yContacto + 136);

        g2.setColor(new Color(0, 51, 102, 100));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(120, yContacto + 150, ancho - 120, yContacto + 150);

        // ── 9. Pie de página DORSO ────────────────────────────────────
        try {
            Image piePaginaBack = ImageIO.read(getClass().getResourceAsStream("/Imagenes/pie-pagina-back.png"));
            int pieAlto = 180;
            int yPie    = alto - pieAlto;
            Shape clipPie = new java.awt.geom.RoundRectangle2D.Float(0, yPie, ancho, pieAlto, 0, 0);
            g2.setClip(clipPie);
            g2.drawImage(piePaginaBack, 0, yPie, ancho, pieAlto, null);
            g2.setClip(null);
        } catch (Exception e) {
            dibujarFranjaInferior(g2, ancho, alto, azulOscuro, azulMedio, new Color(80, 160, 50));
        }

        g2.dispose();
        return bi;
    }

    // ─────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────

    private void dibujarCapsula(Graphics2D g2, String texto,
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

    private void dibujarFranjaInferior(Graphics2D g2, int ancho, int alto,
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
    // VISTA PREVIA Y TABLAS
    // ─────────────────────────────────────────────────────────────────

    private void actualizarVistaPrevia() {
        try {
            String codigo = obtenerCodigoSeleccionado();
            BufferedImage[] caras = dibujarCarnet(codigo);
            Image dimg = caras[0].getScaledInstance(
                    vista.lblCarnetAlu.getWidth(),
                    vista.lblCarnetAlu.getHeight(),
                    Image.SCALE_SMOOTH);
            vista.lblCarnetAlu.setIcon(new ImageIcon(dimg));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void listarTablaInferior(String valor) {
        actualizarTablaInferior();
    }

    public void actualizarTablaInferior() {
        File folder = new File(RUTA_CARNETS);
        DefaultTableModel model = (DefaultTableModel) vista.tableAlumnosQR_Resultados.getModel();
        model.setRowCount(0);
        if (folder.exists() && folder.isDirectory()) {
            // Solo _FRENTE.png para no duplicar filas
            File[] archivos = folder.listFiles((dir, name) ->
                    name.toLowerCase().endsWith("_frente.png"));
            if (archivos != null) {
                for (File f : archivos) {
                    String codigoStr = f.getName()
                            .replace("_FRENTE.png", "")
                            .replace("_frente.png", "");
                    Alumno a = dao.buscarPorCodigo(codigoStr);
                    if (a != null) {
                        Object[] ob = {a.getApellidos(), a.getNombres(), a.getDni(), a.getGrado(), a.getCodigo()};
                        model.addRow(ob);
                    }
                }
            }
        }
    }

    private String obtenerCodigoSeleccionado() {
        int fSup = vista.tableAlumnosQR.getSelectedRow();
        int fInf = vista.tableAlumnosQR_Resultados.getSelectedRow();
        if (fInf != -1) return vista.tableAlumnosQR_Resultados.getValueAt(fInf, 4).toString();
        if (fSup != -1) return vista.tableAlumnosQR.getValueAt(fSup, 0).toString();
        return "";
    }

    private void llenarCamposDesdeTabla(JTable tabla, int fila) {
        vista.txtNombreAluQR.setText(tabla.getValueAt(fila, 1).toString());
        vista.txtApellidoAluQR.setText(tabla.getValueAt(fila, 2).toString());
        vista.txtDniAluQR.setText(tabla.getValueAt(fila, 3).toString());
        vista.txtGradoAluQR.setText(tabla.getValueAt(fila, 4).toString());
        vista.txtSeccionAluQR.setText(tabla.getValueAt(fila, 5).toString());
        
        String codigo = tabla.getValueAt(fila, 0).toString();
    Alumno a = dao.buscarPorCodigo(codigo);
    telefonoAlumno = (a != null && a.getTelefono() != null) ? a.getTelefono() : "N/A";
    }

    private void llenarCamposDesdeResultados(int fila) {
        vista.txtApellidoAluQR.setText(vista.tableAlumnosQR_Resultados.getValueAt(fila, 0).toString());
        vista.txtNombreAluQR.setText(vista.tableAlumnosQR_Resultados.getValueAt(fila, 1).toString());
        vista.txtDniAluQR.setText(vista.tableAlumnosQR_Resultados.getValueAt(fila, 2).toString());
        vista.txtGradoAluQR.setText(vista.tableAlumnosQR_Resultados.getValueAt(fila, 3).toString());
        vista.tableAlumnosQR.clearSelection();
        
            String codigo = vista.tableAlumnosQR_Resultados.getValueAt(fila, 4).toString();
    Alumno a = dao.buscarPorCodigo(codigo);
    telefonoAlumno = (a != null && a.getTelefono() != null) ? a.getTelefono() : "N/A";
    }

    private void limpiarTodo() {
        vista.txtNombreAluQR.setText("");
        vista.txtApellidoAluQR.setText("");
        vista.txtDniAluQR.setText("");
        vista.txtGradoAluQR.setText("");
        vista.txtSeccionAluQR.setText("");
        vista.lblCarnetAlu.setIcon(null);
        rutaFotoTemporal = "";
        vista.tableAlumnosQR.clearSelection();
        vista.tableAlumnosQR_Resultados.clearSelection();
        telefonoAlumno = "";
    }

    public void listarTablaSuperior() {
        List<Alumno> lista = dao.listar("");
        DefaultTableModel model = (DefaultTableModel) vista.tableAlumnosQR.getModel();
        model.setRowCount(0);
        for (Alumno a : lista) {
            Object[] ob = {a.getCodigo(), a.getNombres(), a.getApellidos(), a.getDni(), a.getGrado(), a.getSeccion()};
            model.addRow(ob);
        }
    }
}