import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import conexion.conexion;
import java.awt.FileDialog;
import java.awt.Frame;
import java.io.File;
import java.io.FileOutputStream;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ExportarComprobantePDF {

    public static void main(String[] args) {
        generarUltimoComprobantePDF();
    }

    public static void generarUltimoComprobantePDF() {
        final String sql =
            "SELECT cmp.IdComprobante, cmp.Tipo, cmp.Numero, cmp.Codigo, cmp.Fecha, cmp.Hora, " +
            "cmp.Igv, cmp.Subtotal, cmp.Total, " +
            "COALESCE(cli.Nombre || ' ' || cli.Apellido, '') AS ClienteNombre, " +
            "COALESCE(cli.DNI, '') AS ClienteDNI, " +
            "COALESCE(cli.RUC, '') AS ClienteRUC, " +
            "COALESCE(p.Metodo, '') AS MetodoPago, " +
            "COALESCE(ped.NumeroDePedido, '') AS PedidoNumero, " +
            "COALESCE(emp.Nombre || ' ' || emp.Apellido, '') AS EmpleadoNombre " +
            "FROM Comprobante cmp " +
            "LEFT JOIN Cliente cli ON cmp.IdCliente = cli.IdCliente " +
            "LEFT JOIN Pago p ON cmp.IdPago = p.IdPago " +
            "LEFT JOIN Pedido ped ON cmp.IdPedido = ped.IdPedido " +
            "LEFT JOIN Empleado emp ON cmp.IdEmpleado = emp.IdEmpleado " +
            "ORDER BY cmp.IdComprobante DESC LIMIT 1;";

        try {
            String userHome = System.getProperty("user.home");
            String carpetaDescargas = userHome + File.separator + "Downloads";

            FileDialog fd = new FileDialog((Frame) null, "Guardar Comprobante", FileDialog.SAVE);
            fd.setDirectory(carpetaDescargas);
            fd.setFile("Comprobante.pdf");
            fd.setVisible(true);

            String fileName = fd.getFile();
            String directory = fd.getDirectory();
            if (fileName == null || directory == null) {
                System.out.println("Cancelado por usuario.");
                return;
            }

            String ruta = directory + fileName;
            if (!ruta.toLowerCase().endsWith(".pdf")) ruta += ".pdf";

            try (Connection conn = conexion.getInstancia().conectar();
                 Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql);
                 FileOutputStream fos = new FileOutputStream(ruta)) {

                Document doc = new Document(PageSize.A4, 36, 36, 72, 36);
                PdfWriter.getInstance(doc, fos);
                doc.open();

                if (rs.next()) {
                    // ==== CABECERA ====
                    Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.BLACK);

                    Paragraph empresa = new Paragraph("MI EMPRESA S.A.C.\nRUC: 20123456789",
                            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
                    empresa.setAlignment(Element.ALIGN_CENTER);
                    empresa.setSpacingAfter(10f);
                    doc.add(empresa);

                    Paragraph titulo = new Paragraph("COMPROBANTE - " + rs.getString("Tipo"), titleFont);
                    titulo.setAlignment(Element.ALIGN_CENTER);
                    titulo.setSpacingAfter(10f);
                    doc.add(titulo);

                    // Número y Fecha
                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                    SimpleDateFormat stf = new SimpleDateFormat("HH:mm");
                    Paragraph datosComprobante = new Paragraph(
                        "N°: " + rs.getString("Numero") + "   |   " +
                        "Fecha: " + sdf.format(rs.getDate("Fecha")) + "   |   " +
                        "Hora: " + stf.format(rs.getTime("Hora")),
                        FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK)
                    );
                    datosComprobante.setAlignment(Element.ALIGN_CENTER);
                    datosComprobante.setSpacingAfter(20f);
                    doc.add(datosComprobante);

                    // ==== DATOS DEL CLIENTE ====
                    PdfPTable clienteTable = new PdfPTable(2);
                    clienteTable.setWidthPercentage(100);
                    clienteTable.setSpacingAfter(15f);

                    clienteTable.addCell(getCell("Cliente:", PdfPCell.ALIGN_LEFT, true));
                    clienteTable.addCell(getCell(rs.getString("ClienteNombre"), PdfPCell.ALIGN_LEFT, false));

                    clienteTable.addCell(getCell("DNI:", PdfPCell.ALIGN_LEFT, true));
                    clienteTable.addCell(getCell(rs.getString("ClienteDNI"), PdfPCell.ALIGN_LEFT, false));

                    clienteTable.addCell(getCell("RUC:", PdfPCell.ALIGN_LEFT, true));
                    clienteTable.addCell(getCell(rs.getString("ClienteRUC"), PdfPCell.ALIGN_LEFT, false));

                    clienteTable.addCell(getCell("Método de Pago:", PdfPCell.ALIGN_LEFT, true));
                    clienteTable.addCell(getCell(rs.getString("MetodoPago"), PdfPCell.ALIGN_LEFT, false));

                    clienteTable.addCell(getCell("Pedido:", PdfPCell.ALIGN_LEFT, true));
                    clienteTable.addCell(getCell(rs.getString("PedidoNumero"), PdfPCell.ALIGN_LEFT, false));

                    clienteTable.addCell(getCell("Empleado:", PdfPCell.ALIGN_LEFT, true));
                    clienteTable.addCell(getCell(rs.getString("EmpleadoNombre"), PdfPCell.ALIGN_LEFT, false));

                    doc.add(clienteTable);

                    // ==== TOTALES ====
                    DecimalFormat df = new DecimalFormat("#,##0.00");
                    PdfPTable totales = new PdfPTable(2);
                    totales.setWidthPercentage(40);
                    totales.setHorizontalAlignment(Element.ALIGN_RIGHT);

                    totales.addCell(getCell("Subtotal:", PdfPCell.ALIGN_RIGHT, true));
                    totales.addCell(getCell(df.format(rs.getDouble("Subtotal")), PdfPCell.ALIGN_RIGHT, false));

                    totales.addCell(getCell("IGV:", PdfPCell.ALIGN_RIGHT, true));
                    totales.addCell(getCell(df.format(rs.getDouble("Igv")), PdfPCell.ALIGN_RIGHT, false));

                    totales.addCell(getCell("TOTAL:", PdfPCell.ALIGN_RIGHT, true));
                    totales.addCell(getCell(df.format(rs.getDouble("Total")), PdfPCell.ALIGN_RIGHT, false));

                    doc.add(totales);

                    // ==== PIE ====
                    Paragraph pie = new Paragraph(
                        "\nGracias por su compra.\nDocumento generado automáticamente el " +
                        new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()),
                        FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, BaseColor.GRAY)
                    );
                    pie.setAlignment(Element.ALIGN_CENTER);
                    doc.add(pie);
                }

                doc.close();
                System.out.println("Comprobante generado en: " + ruta);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static PdfPCell getCell(String text, int alignment, boolean bold) {
        Font f = bold ?
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10) :
                FontFactory.getFont(FontFactory.HELVETICA, 10);
        PdfPCell cell = new PdfPCell(new Phrase(text == null ? "" : text, f));
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(5);
        return cell;
    }
}
