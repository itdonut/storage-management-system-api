package com.api.StorageManagement.StorageManagement.service.export;

import java.io.OutputStream;
import java.util.List;
import java.util.Map;

/**
 * Strategy interface for export formats.
 */
public interface ExportStrategy {

    /**
     * @return The format identifier (e.g., "excel", "pdf")
     */
    String getFormat();

    /**
     * @return The MIME content type for the response
     */
    String getContentType();

    /**
     * @return The file extension (e.g., ".xlsx", ".pdf")
     */
    String getFileExtension();

    /**
     * Writes item data to the output stream.
     * Streaming: data is written directly to the response output stream
     * to avoid loading everything into memory.
     */
    void export(List<Map<String, Object>> data, OutputStream outputStream) throws Exception;
}
