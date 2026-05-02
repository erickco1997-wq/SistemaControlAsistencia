/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package asistenciaapp;

import Controlador.LoginControlador;
import Modelo.Usuario;
import Modelo.UsuarioDAO;
import Vista.LoginVista;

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
    
    lv.setVisible(true);
    lv.setLocationRelativeTo(null);
    }
    
}
