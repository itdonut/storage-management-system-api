package com.api.StorageManagement.StorageManagement.service;

import com.api.StorageManagement.StorageManagement.document.Item;
import com.api.StorageManagement.StorageManagement.service.export.ExportStrategy;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExportService {

    private final List<ExportStrategy> strategies;
    private final MongoTemplate mongoTemplate;
    private Map<String, ExportStrategy> strategyMap;

    @PostConstruct
    void init() {
        strategyMap = strategies.stream()
                .collect(Collectors.toMap(ExportStrategy::getFormat, Function.identity()));
    }

    public ExportStrategy getStrategy(String format) {
        ExportStrategy strategy = strategyMap.get(format.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Unsupported export format: " + format
                            + ". Supported: " + strategyMap.keySet());
        }
        return strategy;
    }

    public StreamingResponseBody exportItems(String format,
            LocalDateTime startDate,
            LocalDateTime endDate) {
        ExportStrategy strategy = getStrategy(format);

        return outputStream -> {
            // Query items with optional date filter
            Query query = new Query();
            if (startDate != null && endDate != null) {
                query.addCriteria(Criteria.where("createdAt")
                        .gte(startDate).lte(endDate));
            } else if (startDate != null) {
                query.addCriteria(Criteria.where("createdAt").gte(startDate));
            } else if (endDate != null) {
                query.addCriteria(Criteria.where("createdAt").lte(endDate));
            }

            List<Item> items = mongoTemplate.find(query, Item.class);

            // Convert items to flat maps for export
            List<Map<String, Object>> data = items.stream()
                    .map(this::itemToMap)
                    .collect(Collectors.toList());

            try {
                strategy.export(data, outputStream);
            } catch (Exception e) {
                throw new RuntimeException("Export failed", e);
            }
        };
    }

    private Map<String, Object> itemToMap(Item item) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("ID", item.getId());
        map.put("Name", item.getName());
        map.put("Description", item.getDescription());
        map.put("Category", item.getCategory());
        map.put("Quantity", item.getQuantity());
        map.put("Created By", item.getCreatedBy());
        map.put("Created At", item.getCreatedAt() != null ? item.getCreatedAt().toString() : "");
        map.put("Updated At", item.getUpdatedAt() != null ? item.getUpdatedAt().toString() : "");

        // Flatten dynamic attributes
        if (item.getAttributes() != null) {
            item.getAttributes().forEach((key, value) -> map.put("attr:" + key, value));
        }

        return map;
    }
}
