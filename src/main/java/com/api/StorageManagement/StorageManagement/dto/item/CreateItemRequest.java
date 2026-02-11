package com.api.StorageManagement.StorageManagement.dto.item;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateItemRequest {

    @NotBlank(message = "Item name is required")
    private String name;

    private String description;

    private String category;

    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;

    private Map<String, Object> attributes;
}
