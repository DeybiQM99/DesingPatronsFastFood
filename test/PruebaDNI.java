import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class PruebaDNI {

    public static void main(String[] args) {
        String dni = "75187638"; // Tu DNI de prueba
        String apiKey = "a14567cd31a1c59b65334a29955032b1"; // Tu API Key
        String urlStr = "https://peruapi.com/api/dni/" + dni;

        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("X-API-KEY", apiKey);

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();

                // Parse JSON
                JsonObject json = JsonParser.parseString(response.toString()).getAsJsonObject();

                // Obtener valores con seguridad
                String nombres = json.has("nombres") && !json.get("nombres").isJsonNull() ? json.get("nombres").getAsString() : "";
                String apellidoPaterno = json.has("apellido_paterno") && !json.get("apellido_paterno").isJsonNull() ? json.get("apellido_paterno").getAsString() : "";
                String apellidoMaterno = json.has("apellido_materno") && !json.get("apellido_materno").isJsonNull() ? json.get("apellido_materno").getAsString() : "";
                String mensaje = json.has("mensaje") && !json.get("mensaje").isJsonNull() ? json.get("mensaje").getAsString() : "";

                // Mostrar información ordenada
                System.out.println("===== INFORMACIÓN DEL DNI =====");
                System.out.println("DNI: " + dni);
                System.out.println("Nombres: " + nombres);
                System.out.println("Apellido Paterno: " + apellidoPaterno);
                System.out.println("Apellido Materno: " + apellidoMaterno);
                System.out.println("Mensaje del API: " + mensaje);

            } else {
                System.out.println("Error HTTP: " + responseCode);
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder errorResp = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    errorResp.append(line);
                }
                in.close();
                System.out.println("Respuesta error: " + errorResp.toString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
