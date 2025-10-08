/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package capadatos;

import capadatos.Interface.ClienteInterface;
import capaentidades.Cliente;
import conexion.conexion;
import java.beans.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import java.util.List;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javax.swing.JOptionPane;

public class ClienteDAO implements ClienteInterface {

    private boolean confirmacion;
    private final conexion cnx;

    public ClienteDAO() {
        this.cnx = conexion.getInstancia();
    }

    @Override
    public boolean insertar(Cliente cli) {
        String sql = "INSERT INTO Cliente(Nombre, Apellido_Paterno, Apellido_Materno, DNI, Telefono, Direccion, Raz_social, RUC, Departamento, Provincia, Distrito, Estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        boolean confirmacion = false;

        try (Connection conn = cnx.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cli.getNombre());
            ps.setString(2, cli.getApellido());
            ps.setString(3, cli.getApellidoMaterno());
            ps.setString(4, cli.getDni());
            ps.setString(5, cli.getTelefono());
            ps.setString(6, cli.getDireccion());
            ps.setString(7, cli.getRazonSocial());
            ps.setString(8, cli.getRuc());
            ps.setString(9, cli.getDepartamento());
            ps.setString(10, cli.getProvincia());
            ps.setString(11, cli.getDistrito());
            ps.setString(12, cli.getEstado());

            int fila = ps.executeUpdate();
            confirmacion = fila > 0;

        } catch (SQLException e) {
            confirmacion = false;
            JOptionPane.showMessageDialog(null, "Error al insertar Cliente: " + e.getMessage());
        }

        return confirmacion;
    }

    @Override
    public List<Cliente> listar(String texto) {
        List<Cliente> lista = new ArrayList<>();
        String sql = """
                 SELECT IdCliente,
                        Nombre,
                        Apellido_paterno,
                        Apellido_Materno,
                        DNI,
                        Telefono,
                        Direccion,
                        Raz_social,
                        RUC,
                        Departamento,
                        Provincia,
                        Distrito,
                        Estado
                 FROM Cliente
                 WHERE Nombre ILIKE ? OR Apellido_paterno ILIKE ? OR Apellido_Materno ILIKE ?
                 ORDER BY IdCliente ASC;
                 """;
        try (Connection conn = cnx.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");
            ps.setString(3, "%" + texto + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Cliente cli = new Cliente();
                cli.setIdCliente(rs.getInt("IdCliente"));
                cli.setNombre(rs.getString("Nombre"));
                cli.setApellido(rs.getString("Apellido_paterno"));
                cli.setApellidoMaterno(rs.getString("Apellido_Materno"));
                cli.setDni(rs.getString("DNI"));
                cli.setTelefono(rs.getString("Telefono"));
                cli.setDireccion(rs.getString("Direccion"));
                cli.setRazonSocial(rs.getString("Raz_social"));
                cli.setRuc(rs.getString("RUC"));
                cli.setDepartamento(rs.getString("Departamento"));
                cli.setProvincia(rs.getString("Provincia"));
                cli.setDistrito(rs.getString("Distrito"));
                cli.setEstado(rs.getString("Estado"));
                lista.add(cli);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar Clientes: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizar(Cliente cli) {
        boolean confirmacion = false;
        String sql = """
        UPDATE Cliente SET
            Nombre = ?,
            Apellido_paterno = ?,
            Apellido_Materno = ?,
            DNI = ?,
            Telefono = ?,
            Direccion = ?,
            Raz_social = ?,
            RUC = ?,
            Departamento = ?,
            Provincia = ?,
            Distrito = ?,
            Estado = ?
        WHERE IdCliente = ?
    """;

        try (Connection conn = cnx.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cli.getNombre());
            ps.setString(2, cli.getApellido());
            ps.setString(3, cli.getApellidoMaterno());
            ps.setString(4, cli.getDni());
            ps.setString(5, cli.getTelefono());
            ps.setString(6, cli.getDireccion());
            ps.setString(7, cli.getRazonSocial());
            ps.setString(8, cli.getRuc());
            ps.setString(9, cli.getDepartamento());
            ps.setString(10, cli.getProvincia());
            ps.setString(11, cli.getDistrito());
            ps.setString(12, cli.getEstado());
            ps.setInt(13, cli.getIdCliente());

            int fila = ps.executeUpdate();
            confirmacion = fila > 0;
        } catch (SQLException e) {
            confirmacion = false;
            JOptionPane.showMessageDialog(null, "Error al actualizar Cliente: " + e.getMessage());
        }
        return confirmacion;
    }

    @Override
    public boolean eliminar(Cliente cli) {
        String sql = "DELETE FROM Cliente WHERE IdCliente=?";
        try (Connection conn = cnx.conectar(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cli.getIdCliente());
            int fila = ps.executeUpdate();
            confirmacion = fila > 0;
        } catch (SQLException e) {
            confirmacion = false;
            JOptionPane.showMessageDialog(null, "Error al eliminar Cliente: " + e.getMessage());
        }
        return confirmacion;
    }

    @Override
    public List<Cliente> seleccionar() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT IdCliente, Nombre FROM Cliente ORDER BY IdCliente ASC";
        try (Connection conn = cnx.conectar(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cli = new Cliente();
                cli.setIdCliente(rs.getInt("IdCliente"));
                cli.setNombre(rs.getString("Nombre"));
                lista.add(cli);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar clientes en combo: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public int insertarID(Cliente cli) {
        int idGenerado = -1;
        String sql = """
        INSERT INTO Cliente(
            Nombre, Apellido_Paterno, Apellido_Materno, DNI, Telefono,
            Direccion, Raz_social, RUC, Departamento, Provincia,
            Distrito, Estado
        ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
    """;

        try (Connection conn = cnx.conectar(); PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cli.getNombre());
            ps.setString(2, cli.getApellido());
            ps.setString(3, cli.getApellidoMaterno());
            ps.setString(4, cli.getDni());
            ps.setString(5, cli.getTelefono());
            ps.setString(6, cli.getDireccion());
            ps.setString(7, cli.getRazonSocial());
            ps.setString(8, cli.getRuc());
            ps.setString(9, cli.getDepartamento());
            ps.setString(10, cli.getProvincia());
            ps.setString(11, cli.getDistrito());
            ps.setString(12, cli.getEstado());

            int filas = ps.executeUpdate();

            if (filas > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getInt(1);
                        cli.setIdCliente(idGenerado);
                    }
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al insertar Cliente: " + e.getMessage());
        }

        return idGenerado;
    }
    private final String API_URL = "https://api.peruapi.com/dni/";
    private final String API_KEY = "a14567cd31a1c59b65334a29955032b1"; // tu clave

    public Cliente obtenerDatosPorDNI(String dni) {
        Cliente cli = null;
        try {
            URL url = new URL(API_URL + dni);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("X-API-KEY", API_KEY);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            int status = conn.getResponseCode();

            BufferedReader reader;
            if (status == 200) {
                reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                // Parse JSON
                JsonObject json = JsonParser.parseString(response.toString()).getAsJsonObject();

                if ("200".equals(json.get("code").getAsString())) {
                    cli = new Cliente();
                    cli.setDni(json.get("dni").getAsString());
                    cli.setNombre(json.get("nombres").getAsString());
                    cli.setApellido(json.get("apellido_paterno").getAsString());
                    cli.setApellidoMaterno(json.get("apellido_materno").getAsString());
                } else {
                    JOptionPane.showMessageDialog(null, "No se encontró información para el DNI.");
                }

            } else {
                reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder errorResponse = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    errorResponse.append(line);
                }
                reader.close();
                JOptionPane.showMessageDialog(null, "Error HTTP: " + status + "\n" + errorResponse.toString());
            }

            conn.disconnect();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al consultar DNI: " + e.getMessage());
        }

        return cli;
    }

}
