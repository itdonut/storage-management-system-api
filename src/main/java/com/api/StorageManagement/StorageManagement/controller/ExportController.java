package com.api.StorageManagement.StorageManagement.controller;

import com.api.StorageManagement.StorageManagement.service.ExportService;
import com.api.StorageManagement.StorageManagement.service.export.ExportStrategy;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ExportController {

    private final ExportService exportService;

    @GetMapping("/items")
    @PreAuthorize("hasAuthority('EXPORT_DATA')")
    public ResponseEntity<StreamingResponseBody> exportItems(
            @RequestParam(defaultValue = "excel") String format,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        ExportStrategy strategy = exportService.getStrategy(format);
        StreamingResponseBody body = exportService.exportItems(format, startDate, endDate);

        String filename = "items_export" + strategy.getFileExtension();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, strategy.getContentType())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .body(body);
    }
}
