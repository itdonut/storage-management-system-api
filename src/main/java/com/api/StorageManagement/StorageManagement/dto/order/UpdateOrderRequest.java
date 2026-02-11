package com.api.StorageManagement.StorageManagement.dto.order;

import com.api.StorageManagement.StorageManagement.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateOrderRequest {

    private OrderStatus status;
    private Integer quantity;
    private String notes;
}
