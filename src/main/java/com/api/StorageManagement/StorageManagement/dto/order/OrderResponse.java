package com.api.StorageManagement.StorageManagement.dto.order;

import com.api.StorageManagement.StorageManagement.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long id;
    private String itemId;
    private Long userId;
    private OrderStatus status;
    private Integer quantity;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
