/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package capapresentacion;

import capaentidades.PedidoDetalle;
import capaentidades.Producto;
import capanegocio.ProductoNegocio;
import javax.swing.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FrmDetalleProducto extends JDialog {

   private JTable tblProductos;
    private JButton btnSeleccionar, btnCancelar;
    private List<PedidoDetalle> detallesSeleccionados;

    public FrmDetalleProducto(Window parent, List<Producto> productosDisponibles) {
        super(parent, "Seleccionar Productos", Dialog.ModalityType.APPLICATION_MODAL);
        setSize(700, 400);
        setLocationRelativeTo(parent);
        detallesSeleccionados = new ArrayList<>();

        // 👇 Ahora incluye Subtotal
        String[] columnas = {"ID", "Producto", "Descripción", "Precio", "Cantidad", "Subtotal"};

        // Modelo editable solo en "Cantidad"
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 4; // solo Cantidad editable
            }
        };

        tblProductos = new JTable(model);

        // Cargar productos en la tabla
        for (Producto p : productosDisponibles) {
            int cantidadInicial = 1;
            double subtotal = cantidadInicial * p.getPrecio();
            model.addRow(new Object[]{
                p.getIdProducto(),
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                cantidadInicial,
                subtotal
            });
        }

        JScrollPane scroll = new JScrollPane(tblProductos);

        btnSeleccionar = new JButton("Seleccionar ✔");
        btnCancelar = new JButton("Cancelar ✖");
        JPanel pnlBotones = new JPanel();
        pnlBotones.add(btnSeleccionar);
        pnlBotones.add(btnCancelar);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(scroll, BorderLayout.CENTER);
        getContentPane().add(pnlBotones, BorderLayout.SOUTH);

        btnSeleccionar.addActionListener(e -> seleccionarProductos());
        btnCancelar.addActionListener(e -> dispose());

        // Listener para actualizar subtotal al cambiar Cantidad
        model.addTableModelListener(e -> {
            int fila = e.getFirstRow();
            int columna = e.getColumn();
            if (columna == 4 && fila >= 0) { // Cantidad
                try {
                    int cantidad = Integer.parseInt(model.getValueAt(fila, 4).toString());
                    double precio = Double.parseDouble(model.getValueAt(fila, 3).toString());
                    double subtotal = cantidad * precio;

                    // 👇 Actualiza el subtotal en la columna 5
                    model.setValueAt(subtotal, fila, 5);
                } catch (Exception ex) {
                    model.setValueAt(1, fila, 4); // vuelve a 1 si hay error
                }
            }
        });
    }

    private void seleccionarProductos() {
    if (tblProductos.isEditing()) {
        tblProductos.getCellEditor().stopCellEditing();
    }

    int[] filas = tblProductos.getSelectedRows();
    ProductoNegocio negocio = new ProductoNegocio(); // 👈 para actualizar stock

    for (int fila : filas) {
        int idProducto = (int) tblProductos.getValueAt(fila, 0);
        String nombreProducto = (String) tblProductos.getValueAt(fila, 1);
        double precioUnitario = Double.parseDouble(tblProductos.getValueAt(fila, 3).toString());
        int cantidad = Integer.parseInt(tblProductos.getValueAt(fila, 4).toString());
        double subtotal = Double.parseDouble(tblProductos.getValueAt(fila, 5).toString());

        PedidoDetalle detalle = new PedidoDetalle();
        detalle.setIdProducto(idProducto);
        detalle.setNombreProducto(nombreProducto);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(precioUnitario);
        detalle.setSubtotal(subtotal);

        detallesSeleccionados.add(detalle);

        // 👉 Actualizar stock en BD
        Producto p = negocio.buscarPorId(idProducto); // necesitas un método que traiga el stock actual
        int nuevoStock = p.getStock() - cantidad;
        negocio.actualizarStock(idProducto, nuevoStock);
    }
    dispose();
}

}
