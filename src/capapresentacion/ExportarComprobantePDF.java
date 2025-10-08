/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package capapresentacion;

import capaentidades.Comprobante;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.awt.FileDialog;
import java.awt.Frame;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import javax.swing.JOptionPane;

public class ExportarComprobantePDF {

    public static void generarPDF(Comprobante c, String ruta) {
        try {
            Document doc = new Document(PageSize.A4, 36, 36, 72, 36);
            PdfWriter.getInstance(doc, new FileOutputStream(ruta));
            doc.open();
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph empresa = new Paragraph("MI EMPRESA S.A.C.\nRUC: 20123456789", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
            empresa.setAlignment(Element.ALIGN_CENTER);
            empresa.setSpacingAfter(10f);
            doc.add(empresa);

            Paragraph titulo = new Paragraph("COMPROBANTE - " + c.getTipo(), titleFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(10f);
            doc.add(titulo);

            // ===== DATOS DEL CLIENTE =====
            PdfPTable clienteTable = new PdfPTable(2);
            clienteTable.setWidthPercentage(100);
            clienteTable.setSpacingAfter(15f);

            clienteTable.addCell(getCell("Cliente:", PdfPCell.ALIGN_LEFT, true));
            clienteTable.addCell(getCell(c.getClienteNombre(), PdfPCell.ALIGN_LEFT, false));

            clienteTable.addCell(getCell("DNI:", PdfPCell.ALIGN_LEFT, true));
            clienteTable.addCell(getCell(c.getClienteDNI(), PdfPCell.ALIGN_LEFT, false));

            clienteTable.addCell(getCell("RUC:", PdfPCell.ALIGN_LEFT, true));
            clienteTable.addCell(getCell(c.getClienteRUC(), PdfPCell.ALIGN_LEFT, false));

            clienteTable.addCell(getCell("Método de Pago:", PdfPCell.ALIGN_LEFT, true));
            clienteTable.addCell(getCell(c.getMetodoPago(), PdfPCell.ALIGN_LEFT, false));

            clienteTable.addCell(getCell("Pedido:", PdfPCell.ALIGN_LEFT, true));
            clienteTable.addCell(getCell(c.getPedidoNumero(), PdfPCell.ALIGN_LEFT, false));

            clienteTable.addCell(getCell("Empleado:", PdfPCell.ALIGN_LEFT, true));
            clienteTable.addCell(getCell(c.getEmpleadoNombre(), PdfPCell.ALIGN_LEFT, false));

            doc.add(clienteTable);

            // ===== TOTALES =====
            DecimalFormat df = new DecimalFormat("#,##0.00");
            PdfPTable totales = new PdfPTable(2);
            totales.setWidthPercentage(40);
            totales.setHorizontalAlignment(Element.ALIGN_RIGHT);

            totales.addCell(getCell("Subtotal:", PdfPCell.ALIGN_RIGHT, true));
            totales.addCell(getCell(df.format(c.getSubtotal()), PdfPCell.ALIGN_RIGHT, false));

            totales.addCell(getCell("IGV:", PdfPCell.ALIGN_RIGHT, true));
            totales.addCell(getCell(df.format(c.getIgv()), PdfPCell.ALIGN_RIGHT, false));

            totales.addCell(getCell("TOTAL:", PdfPCell.ALIGN_RIGHT, true));
            totales.addCell(getCell(df.format(c.getTotal()), PdfPCell.ALIGN_RIGHT, false));

            doc.add(totales);

            // ===== PIE =====
            Paragraph pie = new Paragraph("\nGracias por su compra.\nDocumento generado automáticamente",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9));
            pie.setAlignment(Element.ALIGN_CENTER);
            doc.add(pie);

            doc.close();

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
    public static void generarPDFConDialog(Comprobante c) {
    try {
        String userHome = System.getProperty("user.home");
        String carpetaDescargas = userHome + File.separator + "Downloads";

        FileDialog fd = new FileDialog((Frame) null, "Guardar Comprobante", FileDialog.SAVE);
        fd.setDirectory(carpetaDescargas);
        fd.setFile("Comprobante_" + c.getIdComprobante() + ".pdf");
        fd.setVisible(true);

        String fileName = fd.getFile();
        String directory = fd.getDirectory();
        if (fileName == null || directory == null) {
            System.out.println("Guardado cancelado por el usuario.");
            return;
        }

        String ruta = directory + fileName;
        if (!ruta.toLowerCase().endsWith(".pdf")) ruta += ".pdf";

        // Llamamos al método original para generar el PDF
        generarPDF(c, ruta);

        JOptionPane.showMessageDialog(null, "PDF generado en: " + ruta);

    } catch (Exception e) {
        e.printStackTrace();
    }
}
}
