
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ConsultaRUCDemo {
 
   
    public static void main(String[] args) {
        String ruc = "10751876381"; // Tu RUC de prueba
        String apiKey = "a14567cd31a1c59b65334a29955032b1"; // Tu API Key
        String urlStr = "https://peruapi.com/api/ruc/" + ruc;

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
                String rucResp = json.has("ruc") && !json.get("ruc").isJsonNull() ? json.get("ruc").getAsString() : "";
                String razonSocial = json.has("razon_social") && !json.get("razon_social").isJsonNull() ? json.get("razon_social").getAsString() : "";
                String estado = json.has("estado") && !json.get("estado").isJsonNull() ? json.get("estado").getAsString() : "";
                String condicion = json.has("condicion") && !json.get("condicion").isJsonNull() ? json.get("condicion").getAsString() : "";
                String direccion = json.has("direccion") && !json.get("direccion").isJsonNull() ? json.get("direccion").getAsString() : "";
                String departamento = json.has("departamento") && !json.get("departamento").isJsonNull() ? json.get("departamento").getAsString() : "";
                String provincia = json.has("provincia") && !json.get("provincia").isJsonNull() ? json.get("provincia").getAsString() : "";
                String distrito = json.has("distrito") && !json.get("distrito").isJsonNull() ? json.get("distrito").getAsString() : "";
                String fechaActualizacion = json.has("fecha_actualizacion") && !json.get("fecha_actualizacion").isJsonNull() ? json.get("fecha_actualizacion").getAsString() : "";

                // Mostrar información ordenada
                System.out.println("===== INFORMACIÓN DEL RUC =====");
                System.out.println("RUC: " + rucResp);
                System.out.println("Razón Social: " + razonSocial);
                System.out.println("Estado: " + estado);
                System.out.println("Condición: " + condicion);
                System.out.println("Dirección: " + direccion);
                System.out.println("Departamento: " + departamento);
                System.out.println("Provincia: " + provincia);
                System.out.println("Distrito: " + distrito);
                System.out.println("Última actualización: " + fechaActualizacion);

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

