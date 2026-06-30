package Servicios;  
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class NotificationService {
    private static final String API_URL = "https://api.ultramsg.com/instance181453/messages/chat";
    private static final String TOKEN = "sxveuzl7ei1sqqa8";
    
    public static void enviarNotificacionEntrada(String telefono, String nombre, String hora, String fecha, String estado) {
        String emoji = estado.equalsIgnoreCase("Tarde") ? "⚠️" : "✅";
        String mensaje = "🔔 *Planet School - Informe de Ingreso*\n\nAlumno(a): *" + nombre + "*\n📅 Fecha: " + fecha + "\n⏰ Hora: " + hora + "\n" + emoji + " Estado: " + estado;
        ejecutarEnvio(telefono, mensaje, nombre);
    }

    public static void enviarNotificacionSalida(String telefono, String nombre, String hora, String fecha) {
        String mensaje = "🚪 *Planet School - Control de Salida*\n\nAlumno(a): *" + nombre + "*\n📅 Fecha: " + fecha + "\n⏰ Hora: " + hora;
        ejecutarEnvio(telefono, mensaje, nombre);
    }
    public static void enviarNotificacionEntradaDocente(String telefono, String nombre, String hora, String fecha, String estado) {
    String emoji = estado.equalsIgnoreCase("Tarde") ? "⏳" : "🏢";
    String mensaje = "💼 *Planet School - Control Docente*\n\nEstimado(a) colega: *" + nombre + "*\nSe ha registrado su ingreso.\n📅 Fecha: " + fecha + "\n⏰ Hora: " + hora + "\n" + emoji + " Estado: " + estado;
    ejecutarEnvio(telefono, mensaje, nombre);
}

public static void enviarNotificacionSalidaDocente(String telefono, String nombre, String hora, String fecha) {
    String mensaje = "🚪 *Planet School - Control Docente*\n\nEstimado(a) colega: *" + nombre + "*\nSe ha registrado su salida del establecimiento.\n📅 Fecha: " + fecha + "\n⏰ Hora: " + hora + "\n\n¡Que tenga un excelente descanso!";
    ejecutarEnvio(telefono, mensaje, nombre);
}
    public static void enviarNotificacionInasistencia(String telefono, String nombre, String fecha, boolean esDocente) {
        String header = esDocente ? "🚨 *Planet School - RRHH*" : "🚨 *Planet School - Inasistencia*";
        String sujeto = esDocente ? "estimado docente *" + nombre + "*" : "el alumno(a) *" + nombre + "*";
        String mensaje = header + "\n\nSe le comunica que " + sujeto + " no registró su ingreso el día " + fecha + ".";
        ejecutarEnvio(telefono, mensaje, nombre);
    }

    private static void ejecutarEnvio(String telefono, String mensaje, String nombre) {
    new Thread(() -> {
        HttpURLConnection conn = null;
        try {
            // 1. Limpiar el número: Solo dígitos y asegurar prefijo 51 (sin el +)
            String num = telefono.replaceAll("\\D", ""); 
            if (!num.startsWith("51")) {
                num = "51" + num;
            }

            // 2. Preparar los parámetros para el cuerpo del POST
            String postData = "token=" + TOKEN 
                            + "&to=" + num 
                            + "&body=" + URLEncoder.encode(mensaje, StandardCharsets.UTF_8);

            // 3. Configurar la conexión
            URL url = new URL(API_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

            // 4. Enviar los datos
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = postData.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            // 5. Verificar respuesta
            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                System.out.println("[WhatsApp] OK: " + nombre + " (" + num + ")");
            } else {
                System.err.println("[WhatsApp] Error API: Código " + responseCode);
            }

        } catch (Exception e) {
            System.err.println("[WhatsApp] Excepcion: " + e.getMessage());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }).start();
}
}