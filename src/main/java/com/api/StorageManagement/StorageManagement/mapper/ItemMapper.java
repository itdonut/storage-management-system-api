package com.api.StorageManagement.StorageManagement.mapper;

import com.api.StorageManagement.StorageManagement.document.Item;
import com.api.StorageManagement.StorageManagement.dto.item.CreateItemRequest;
import com.api.StorageManagement.StorageManagement.dto.item.ItemResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ItemMapper {

    ItemResponse toResponse(Item item);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Item toDocument(CreateItemRequest request);
}
