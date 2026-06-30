/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package asistenciaapp;

import Controlador.LoginControlador;
import Modelo.Usuario;
import Modelo.UsuarioDAO;
import Vista.LoginVista;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;

/**
 *
 * @author ERICK
 */
public class AsistenciaApp {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        LoginVista lv = new LoginVista();
    UsuarioDAO uDao = new UsuarioDAO();
    Usuario uMod = new Usuario();
    
    // El orden debe ser: (Vista, DAO, Modelo) según tu código
    LoginControlador lc = new LoginControlador(lv, uDao, uMod);
    ImageIcon iconOriginal = new ImageIcon(AsistenciaApp.class.getResource("/Imagenes/logo_planet.png"));
    Image img = iconOriginal.getImage();
    BufferedImage buf = new BufferedImage(500, 500, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g2 = buf.createGraphics();
    g2.drawImage(img, 0, 0, 500, 500, 250, 0, 750, 500, null);
    g2.dispose();
    lv.setIconImage(buf.getScaledInstance(32, 32, Image.SCALE_SMOOTH));
    
    lv.setVisible(true);
    lv.setLocationRelativeTo(null);
    }
    
}
