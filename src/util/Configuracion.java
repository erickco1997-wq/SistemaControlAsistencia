package util;

import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;
import javax.swing.JOptionPane;

public class Configuracion {

    private static Properties props = new Properties();

    /*static {
    try {
        // Obtiene la ruta donde está el .jar
        String rutaJar = Configuracion.class
                .getProtectionDomain()
                .getCodeSource()
                .getLocation()
                .toURI()
                .getPath();
        
        String ruta = new File(rutaJar).getParent() 
                      + File.separator + "config.properties";

        File archivo = new File(ruta);
        if (!archivo.exists()) {
            JOptionPane.showMessageDialog(null,
                "No se encontró config.properties en:\n" + ruta,
                "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }

        FileInputStream input = new FileInputStream(ruta);
        props.load(input);
        input.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, "Error:\n" + e.getMessage());
        e.printStackTrace();
    }

}*/
    static {
    try {
        String ruta = System.getProperty("user.dir") 
                      + File.separator + "config.properties";
        
        File archivo = new File(ruta);
        if (!archivo.exists()) {
            JOptionPane.showMessageDialog(null, 
                "No se encontró config.properties en:\n" + ruta,
                "Error de configuración", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
        
        FileInputStream input = new FileInputStream(ruta);
        props.load(input);
        input.close();
        
    } catch (Exception e) {
        JOptionPane.showMessageDialog(null, 
            "Error leyendo config.properties:\n" + e.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }
}

    public static String get(String clave) {
        return props.getProperty(clave);
    }
}