package com.api.StorageManagement.StorageManagement.mapper;

import com.api.StorageManagement.StorageManagement.dto.order.OrderResponse;
import com.api.StorageManagement.StorageManagement.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "userId", source = "user.id")
    OrderResponse toResponse(Order order);
}
