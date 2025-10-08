/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package capapresentacion;

import capaentidades.Producto;
import capanegocio.ProductoNegocio;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class fAgregarProducto extends JDialog {
    private JTable tblProductos;
    private DefaultTableModel modelo;
    private femitirpago ventanaPrincipal;

    public fAgregarProducto(femitirpago parent) {
        super((JFrame) null, "Seleccionar Producto", true);
        this.ventanaPrincipal = parent;
        setSize(800, 400);
        setLayout(null);
        setLocationRelativeTo(null);

        // 👇 Columnas de la tabla (agrego Cantidad y Subtotal)
        String[] columnas = {"IdProducto", "Nombre", "Precio", "Stock", "Cantidad", "Subtotal"};

        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // 👈 Solo editable "Cantidad"
            }
        };

        tblProductos = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tblProductos);
        scroll.setBounds(20, 20, 740, 250);
        add(scroll);

        // Botón seleccionar
        JButton btnSeleccionar = new JButton("Agregar");
        btnSeleccionar.setBounds(320, 300, 120, 30);
        add(btnSeleccionar);

        cargarProductos();

        // Evento al hacer clic en Agregar
        btnSeleccionar.addActionListener(e -> seleccionarProducto());

        // Listener para recalcular subtotal al editar cantidad
        modelo.addTableModelListener(e -> {
            int fila = e.getFirstRow();
            int columna = e.getColumn();

            if (columna == 4 && fila >= 0) { // Cantidad
                try {
                    int cantidad = Integer.parseInt(modelo.getValueAt(fila, 4).toString());
                    double precio = Double.parseDouble(modelo.getValueAt(fila, 2).toString());
                    int stock = Integer.parseInt(modelo.getValueAt(fila, 3).toString());

                    // Validar stock
                    if (cantidad > stock) {
                        JOptionPane.showMessageDialog(this, "Stock insuficiente. Disponible: " + stock);
                        modelo.setValueAt(stock, fila, 4); // ajusta a máximo stock
                        cantidad = stock;
                    } else if (cantidad < 1) {
                        modelo.setValueAt(1, fila, 4); // mínimo 1
                        cantidad = 1;
                    }

                    double subtotal = cantidad * precio;
                    modelo.setValueAt(subtotal, fila, 5);
                } catch (Exception ex) {
                    modelo.setValueAt(1, fila, 4);
                }
            }
        });
    }

    private void cargarProductos() {
        ProductoNegocio negocio = new ProductoNegocio();
        List<Producto> lista = negocio.listar1();  // asegúrate que trae el stock
        for (Producto p : lista) {
            int cantidadInicial = 1;
            double subtotal = cantidadInicial * p.getPrecio();
            Object[] fila = {
                p.getIdProducto(),
                p.getNombre(),
                p.getPrecio(),
                p.getStock(),
                cantidadInicial,  // Cantidad por defecto
                subtotal          // Subtotal inicial
            };
            modelo.addRow(fila);
        }
    }

   private void seleccionarProducto() {
    int fila = tblProductos.getSelectedRow();
    if (fila >= 0) {
        int idProducto = (int) modelo.getValueAt(fila, 0);
        String nombre = modelo.getValueAt(fila, 1).toString();
        double precio = Double.parseDouble(modelo.getValueAt(fila, 2).toString());
        int stock = (int) modelo.getValueAt(fila, 3);
        int cantidad = Integer.parseInt(modelo.getValueAt(fila, 4).toString());
        double subtotal = Double.parseDouble(modelo.getValueAt(fila, 5).toString());

        // Validar stock mínimo
        if (cantidad > stock) {
            JOptionPane.showMessageDialog(this, "Stock insuficiente. Disponible: " + stock);
            return;
        }

        // 👉 Restar stock en BD
        int nuevoStock = stock - cantidad;
        ProductoNegocio negocio = new ProductoNegocio();
        negocio.actualizarStock(idProducto, nuevoStock);
        // 👉 Mandar a la ventana principal con stock actualizado
        ventanaPrincipal.agregarDetalleProducto(idProducto, nombre, cantidad, precio, subtotal);

        this.dispose();
    } else {
        JOptionPane.showMessageDialog(this, "Seleccione un producto primero");
    }
}
}