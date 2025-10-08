/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package capadatos;




import capadatos.Interface.ProductoInterface;
import capaentidades.Producto;
import conexion.conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class ProductoDAO implements ProductoInterface {

    private final conexion cnx;
    private boolean confirmacion;

    public ProductoDAO() {
        this.cnx = conexion.getInstancia();
    }

    @Override
    public List<Producto> listar(String texto) {
        List<Producto> lista = new ArrayList<>();
        String sql = """
            SELECT p.IdProducto,
                   p.IdCategoria,
                   c.Nombre AS NombreCategoria,
                   p.Nombre,
                   p.Descripcion,
                   p.Precio,
                   p.Stock
            FROM Producto p
            INNER JOIN Categoria c ON p.IdCategoria = c.IdCategoria
            WHERE p.Nombre ILIKE ?
            ORDER BY p.IdProducto ASC;
        """;

        try (Connection conn = cnx.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto p = new Producto();
                    p.setIdProducto(rs.getInt("IdProducto"));
                    p.setIdCategoria(rs.getInt("IdCategoria"));
                    p.setNombrecategoria(rs.getString("NombreCategoria"));
                    p.setNombre(rs.getString("Nombre"));
                    p.setDescripcion(rs.getString("Descripcion"));
                    p.setPrecio(rs.getDouble("Precio"));
                    p.setStock(rs.getInt("Stock"));
                    lista.add(p);
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar productos: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean insertar(Producto p) {
        String sql = "INSERT INTO Producto (IdCategoria, Nombre, Descripcion, Precio, Stock) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = cnx.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdCategoria());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getStock());

            confirmacion = ps.executeUpdate() > 0;
        } catch (SQLException e) {
            confirmacion = false;
            JOptionPane.showMessageDialog(null, "Error al insertar producto: " + e.getMessage());
        }
        return confirmacion;
    }

    @Override
    public boolean actualizar(Producto p) {
        String sql = """
            UPDATE Producto
               SET IdCategoria = ?, Nombre = ?, Descripcion = ?, Precio = ?, Stock = ?
             WHERE IdProducto = ?
        """;
        try (Connection conn = cnx.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdCategoria());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getDescripcion());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getStock());
            ps.setInt(6, p.getIdProducto());

            confirmacion = ps.executeUpdate() > 0;
        } catch (SQLException e) {
            confirmacion = false;
            JOptionPane.showMessageDialog(null, "Error al actualizar producto: " + e.getMessage());
        }
        return confirmacion;
    }

    @Override
    public boolean eliminar(Producto p) {
        String sql = "DELETE FROM Producto WHERE IdProducto = ?";
        try (Connection conn = cnx.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdProducto());
            confirmacion = ps.executeUpdate() > 0;
        } catch (SQLException e) {
            confirmacion = false;
            JOptionPane.showMessageDialog(null, "Error al eliminar producto: " + e.getMessage());
        }
        return confirmacion;
    }

    @Override
    public List<Producto> seleccionar1() {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT IdProducto, Nombre FROM Producto ORDER BY IdProducto ASC";
        try (Connection conn = cnx.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto p = new Producto();
                p.setIdProducto(rs.getInt("IdProducto"));
                p.setNombre(rs.getString("Nombre"));
                lista.add(p);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al cargar productos en combo: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Producto> listarTodos() {
        List<Producto> lista = new ArrayList<>();
        String sql = """
            SELECT IdProducto, IdCategoria, Nombre, Descripcion, Precio, Stock
              FROM Producto
             ORDER BY IdProducto ASC
        """;

        try (Connection conn = cnx.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Producto p = new Producto();
                p.setIdProducto(rs.getInt("IdProducto"));
                p.setIdCategoria(rs.getInt("IdCategoria"));
                p.setNombre(rs.getString("Nombre"));
                p.setDescripcion(rs.getString("Descripcion"));
                p.setPrecio(rs.getDouble("Precio"));
                p.setStock(rs.getInt("Stock"));
                lista.add(p);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al listar todos los productos: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean actualizarStock(int idProducto, int nuevoStock) {
        String sql = "UPDATE Producto SET Stock = ? WHERE IdProducto = ?";
        try (Connection conn = cnx.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nuevoStock);
            ps.setInt(2, idProducto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al actualizar stock: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Producto buscarPorId(int idProducto) {
        Producto producto = null;
        String sql = "SELECT IdProducto, IdCategoria, Nombre, Descripcion, Precio, Stock FROM Producto WHERE IdProducto = ?";

        try (Connection conn = cnx.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    producto = new Producto();
                    producto.setIdProducto(rs.getInt("IdProducto"));
                    producto.setIdCategoria(rs.getInt("IdCategoria"));
                    producto.setNombre(rs.getString("Nombre"));
                    producto.setDescripcion(rs.getString("Descripcion"));
                    producto.setPrecio(rs.getDouble("Precio"));
                    producto.setStock(rs.getInt("Stock"));
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al buscar producto: " + e.getMessage());
        }
        return producto;
    }


}
