
package capanegocio;

import capadatos.ClienteDAO;
import capadatos.Interface.ClienteInterface;
import capadatos.factory.DAOFactory;
import capadatos.factory.DBType;
import capaentidades.Cliente;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ClienteNegocio {
       
    private final ClienteInterface datos;
    private DefaultTableModel modelotabla;

    /**
     * Constructor por defecto: usa la fábrica POSTGRES
     */
    public ClienteNegocio() {
        this(DAOFactory.getFactory(DBType.POSTGRES));
    }

    /**
     * Constructor con inyección de fábrica (útil para tests o cambiar de motor)
     */
    public ClienteNegocio(DAOFactory factory) {
        this.datos = factory.getClienteDAO();
    }

    // Listar clientes (con búsqueda por nombre o dni)
    public DefaultTableModel listar(String texto) {
        List<Cliente> lista = new ArrayList<>();
        lista.addAll(datos.listar(texto));

        String[] columnas = new String[]{
            "IdCliente", "Nombre", "Apellido", "DNI", "Telefono", "Direccion", "Razon Social", "RUC"
        };
        String[] fila = new String[8];

        this.modelotabla = new DefaultTableModel(null, columnas);

        for (Cliente item : lista) {
            fila[0] = Integer.toString(item.getIdCliente());
            fila[1] = item.getNombre();
            fila[2] = item.getApellido();
            fila[3] = item.getDni();
            fila[4] = item.getTelefono();
            fila[5] = item.getDireccion();
            fila[6] = item.getRazonSocial();
            fila[7] = item.getRuc();
            this.modelotabla.addRow(fila);
        }
        return modelotabla;
    }

    // Insertar cliente
    public String insertar(Cliente cli) {
        if (datos.insertar(cli)) {
            return "✅ Cliente registrado exitosamente";
        } else {
            return "❌ Error al registrar cliente";
        }
    }

    // Actualizar cliente
    public String actualizar(Cliente cli) {
        if (datos.actualizar(cli)) {
            return " Cliente actualizado exitosamente";
        } else {
            return " Error al actualizar cliente";
        }
    }

    // Eliminar cliente
    public String eliminar(Cliente cli) {
        if (datos.eliminar(cli)) {
            return " Cliente eliminado exitosamente";
        } else {
            return " Error al eliminar cliente";
        }
    }

    // Insertar y devolver ID generado
    public int insertarID(Cliente cli) {
        return datos.insertarID(cli);
    }
     
     
     
       private static final String API_KEY = "a14567cd31a1c59b65334a29955032b1";

    /**
     * Consulta datos de un DNI en la API y devuelve un JsonObject con los campos relevantes
     */
    public JsonObject obtenerDatosDNI(String dni) {
        JsonObject resultado = null;

        try {
            String urlStr = "https://peruapi.com/api/dni/" + dni;
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("X-API-KEY", API_KEY);

            int responseCode = conn.getResponseCode();
            if(responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();

                resultado = JsonParser.parseString(response.toString()).getAsJsonObject();

            } else {
                System.out.println("Error HTTP: " + responseCode);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return resultado;
    }

   

/**
 * Consulta datos de un RUC en la API y devuelve un JsonObject con los campos relevantes
 */
public JsonObject obtenerDatosRUC(String ruc) {
    JsonObject resultado = null;

    try {
        String urlStr = "https://peruapi.com/api/ruc/" + ruc;
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("X-API-KEY", API_KEY);

        int responseCode = conn.getResponseCode();
        if(responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();

            resultado = JsonParser.parseString(response.toString()).getAsJsonObject();

        } else {
            System.out.println("Error HTTP: " + responseCode);
        }

    } catch (Exception ex) {
        ex.printStackTrace();
    }

    return resultado;
}
}
