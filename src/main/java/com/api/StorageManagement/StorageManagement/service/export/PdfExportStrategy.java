package com.api.StorageManagement.StorageManagement.service.export;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.OutputStream;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class PdfExportStrategy implements ExportStrategy {

    @Override
    public String getFormat() {
        return "pdf";
    }

    @Override
    public String getContentType() {
        return "application/pdf";
    }

    @Override
    public String getFileExtension() {
        return ".pdf";
    }

    @Override
    public void export(List<Map<String, Object>> data, OutputStream outputStream) throws Exception {
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, outputStream);
        document.open();

        document.add(new Paragraph("Items Export",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
        document.add(new Paragraph(" "));

        if (data.isEmpty()) {
            document.add(new Paragraph("No data available."));
            document.close();
            return;
        }

        // Collect headers
        Set<String> headers = new LinkedHashSet<>();
        data.forEach(row -> headers.addAll(row.keySet()));
        List<String> headerList = List.copyOf(headers);

        PdfPTable table = new PdfPTable(headerList.size());
        table.setWidthPercentage(100);

        // Header row
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        for (String header : headerList) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(java.awt.Color.LIGHT_GRAY);
            cell.setPadding(5);
            table.addCell(cell);
        }

        // Data rows
        Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
        for (Map<String, Object> rowData : data) {
            for (String header : headerList) {
                Object value = rowData.get(header);
                table.addCell(new Phrase(
                        value != null ? value.toString() : "", dataFont));
            }
        }

        document.add(table);
        document.close();
    }
}
