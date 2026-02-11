package com.api.StorageManagement.StorageManagement.document;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Document(collection = "items")
@CompoundIndexes({
        @CompoundIndex(name = "idx_category_created", def = "{'category': 1, 'createdAt': -1}"),
        @CompoundIndex(name = "idx_createdBy_created", def = "{'createdBy': 1, 'createdAt': -1}")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item {

    @Id
    private String id;

    @Indexed
    private String name;

    private String description;

    @Indexed
    private String category;

    private Integer quantity;

    /**
     * Dynamic fields — supports arbitrary key-value pairs,
     * leveraging MongoDB's schemaless nature.
     */
    @Builder.Default
    private Map<String, Object> attributes = new HashMap<>();

    private Long createdBy;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
