package com.api.StorageManagement.StorageManagement.service.export;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.OutputStream;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;

@Component
public class ExcelExportStrategy implements ExportStrategy {

    @Override
    public String getFormat() {
        return "excel";
    }

    @Override
    public String getContentType() {
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }

    @Override
    public String getFileExtension() {
        return ".xlsx";
    }

    @Override
    public void export(List<Map<String, Object>> data, OutputStream outputStream) throws Exception {
        // SXSSFWorkbook: streaming variant — keeps only 100 rows in memory
        try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
            Sheet sheet = workbook.createSheet("Items");

            if (data.isEmpty()) {
                workbook.write(outputStream);
                return;
            }

            // Collect all unique keys for headers
            Set<String> headers = new LinkedHashSet<>();
            data.forEach(row -> headers.addAll(row.keySet()));
            List<String> headerList = List.copyOf(headers);

            // Header row with bold styling
            Row headerRow = sheet.createRow(0);
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            for (int i = 0; i < headerList.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headerList.get(i));
                cell.setCellStyle(headerStyle);
            }

            // Data rows
            for (int rowIdx = 0; rowIdx < data.size(); rowIdx++) {
                Row row = sheet.createRow(rowIdx + 1);
                Map<String, Object> rowData = data.get(rowIdx);

                for (int colIdx = 0; colIdx < headerList.size(); colIdx++) {
                    Cell cell = row.createCell(colIdx);
                    Object value = rowData.get(headerList.get(colIdx));
                    if (value != null) {
                        if (value instanceof Number) {
                            cell.setCellValue(((Number) value).doubleValue());
                        } else {
                            cell.setCellValue(value.toString());
                        }
                    }
                }
            }

            workbook.write(outputStream);
        }
    }
}
