import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;

public class PruebaPDF {
    public static void main(String[] args) {
        try {
            // 1. Carpeta Descargas
            String userHome = System.getProperty("user.home");
            String carpetaDescargas = userHome + File.separator + "Downloads";

            // 2. Ventana nativa "Guardar como..."
            FileDialog fileDialog = new FileDialog((Frame) null, "Guardar reporte PDF", FileDialog.SAVE);
            fileDialog.setDirectory(carpetaDescargas); // 👈 Inicia en Descargas
            fileDialog.setFile("reporte.pdf");         // 👈 Nombre sugerido
            fileDialog.setVisible(true);

            // 3. Verificar si el usuario eligió un archivo
            String nombreArchivo = fileDialog.getFile();
            String directorio = fileDialog.getDirectory();

            if (nombreArchivo != null && directorio != null) {
                String ruta = directorio + nombreArchivo;

                // Asegurar extensión .pdf
                if (!ruta.toLowerCase().endsWith(".pdf")) {
                    ruta += ".pdf";
                }

                // 4. Crear PDF en la ruta elegida
                Document doc = new Document();
                PdfWriter.getInstance(doc, new FileOutputStream(ruta));
                doc.open();
                doc.add(new Paragraph("📂 PDF generado con ventana NATIVA del sistema operativo."));
                doc.close();

                System.out.println("✅ PDF guardado en: " + ruta);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}