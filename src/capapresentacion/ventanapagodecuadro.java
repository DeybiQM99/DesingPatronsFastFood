/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package capapresentacion;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author carlo
 */

public class ventanapagodecuadro {
   private JTable tblProductos;

    public ventanapagodecuadro() {
        tblProductos = new JTable();
        configurarTabla(); // 👈 configurar la tabla al inicio
    }

    private void configurarTabla() {
        String[] columnas = {"Nº", "Producto", "Cantidad", "Precio Unitario", "Subtotal", "Stock"};
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2; // 👈 Solo "Cantidad" editable
            }
        };
        tblProductos.setModel(model);

        // Listener para recalcular subtotal al editar cantidad
        model.addTableModelListener(e -> {
            int fila = e.getFirstRow();
            int columna = e.getColumn();

            if (columna == 2 && fila >= 0) { // columna Cantidad
                try {
                    int cantidad = Integer.parseInt(model.getValueAt(fila, 2).toString());
                    double precio = Double.parseDouble(model.getValueAt(fila, 3).toString());
                    int stock = Integer.parseInt(model.getValueAt(fila, 5).toString());

                    // Validar stock
                    if (cantidad > stock) {
                        JOptionPane.showMessageDialog(null, "Stock insuficiente. Disponible: " + stock);
                        model.setValueAt(stock, fila, 2); // ajusta cantidad al stock
                        cantidad = stock;
                    } else if (cantidad < 1) {
                        model.setValueAt(1, fila, 2); // mínimo 1
                        cantidad = 1;
                    }

                    // Recalcular subtotal
                    double subtotal = cantidad * precio;
                    model.setValueAt(subtotal, fila, 4);
                } catch (Exception ex) {
                    model.setValueAt(1, fila, 2); // valor inválido -> vuelve a 1
                }
            }
        });
    }

    // 👉 Este método se usa desde fAgregarProducto
    public void agregarDetalleProducto(int idProducto, String nombre, int cantidad, double precio, double subtotal, int stock) {
        DefaultTableModel model = (DefaultTableModel) tblProductos.getModel();
        Object[] fila = {
            idProducto,   // Nº
            nombre,       // Producto
            cantidad,     // Cantidad editable
            precio,       // Precio Unitario
            subtotal,     // Subtotal calculado
            stock         // Stock disponible
        };
        model.addRow(fila);
    }

    public JTable getTabla() {
        return tblProductos;
    }
}
