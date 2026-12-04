/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orlando.taqus;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TicketPDF {

    public static File generar(int idVenta, int idMesa, String empleado, double total, List<EmpleadoController.RenglonComanda> renglones) throws Exception {
        File carpeta=new File("tickets");
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        File archivo=new File(carpeta, "ticket_" + idVenta + ".pdf");

        //anncho de ticket 80 mm (226 pt)
        Rectangle tamanoTicket=new Rectangle(226, 520);
        Document doc=new Document(tamanoTicket, 12, 12, 14, 14);
        PdfWriter.getInstance(doc, new FileOutputStream(archivo));
        doc.open();

        Font fTitulo =new Font(Font.COURIER, 12, Font.BOLD);
        Font fNegrita=new Font(Font.COURIER, 8, Font.BOLD);
        Font fNormal=new Font(Font.COURIER, 8, Font.NORMAL);
        Paragraph titulo=new Paragraph("TACOS LOS TAQUS\n", fTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        doc.add(titulo);

        Paragraph folio = new Paragraph("Ticket #" + idVenta + "\n----------------------------------\n", fNormal);
        folio.setAlignment(Element.ALIGN_CENTER);
        doc.add(folio);
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        doc.add(new Paragraph("Fecha:   " + fecha, fNormal));
        doc.add(new Paragraph("Mesa:    #" + idMesa, fNormal));
        doc.add(new Paragraph("Atendio: " + empleado + "\n----------------------------------\n", fNormal));
        PdfPTable tabla = new PdfPTable(new float[]{1.1f, 3.3f, 2.0f});
        tabla.setWidthPercentage(100);
        celda(tabla, "CANT", fNegrita, Element.ALIGN_LEFT);
        celda(tabla, "PRODUCTO", fNegrita, Element.ALIGN_LEFT);
        celda(tabla, "IMPORTE", fNegrita, Element.ALIGN_RIGHT);

        for (int i=0; i<renglones.size(); i++) {
            EmpleadoController.RenglonComanda r=renglones.get(i);
            celda(tabla, ""+r.getCantidad(), fNormal, Element.ALIGN_LEFT);
            celda(tabla, r.getNombreProducto(), fNormal, Element.ALIGN_LEFT);
            celda(tabla, "$"+String.format("%.2f", r.getSubtotal()), fNormal, Element.ALIGN_RIGHT);
        }
        doc.add(tabla);

        Paragraph linea = new Paragraph("----------------------------------", fNormal);
        linea.setAlignment(Element.ALIGN_CENTER);
        doc.add(linea);
        
        Paragraph pTotal = new Paragraph("TOTAL: $"+String.format("%.2f", total), fTitulo);
        pTotal.setAlignment(Element.ALIGN_RIGHT);
        doc.add(pTotal);
        Paragraph pie = new Paragraph("\n¡Gracias por su preferencia!", fNormal);
        pie.setAlignment(Element.ALIGN_CENTER);
        doc.add(pie);

        doc.close();
        if (Desktop.isDesktopSupported() && archivo.exists()) {
            Desktop.getDesktop().open(archivo);
        }
        return archivo;
    }

    private static void celda(PdfPTable tabla, String texto, Font font, int alineacion) {
        PdfPCell c=new PdfPCell(new Phrase(texto, font));
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(alineacion);
        c.setPaddingBottom(3f);
        tabla.addCell(c);
    }
}