package com.api.StorageManagement.StorageManagement.service;

import com.api.StorageManagement.StorageManagement.document.Item;
import com.api.StorageManagement.StorageManagement.dto.item.*;
import com.api.StorageManagement.StorageManagement.exception.ResourceNotFoundException;
import com.api.StorageManagement.StorageManagement.mapper.ItemMapper;
import com.api.StorageManagement.StorageManagement.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;
    private final MongoTemplate mongoTemplate;

    public ItemResponse createItem(CreateItemRequest request, Long userId) {
        Item item = itemMapper.toDocument(request);
        item.setCreatedBy(userId);
        Item savedItem = itemRepository.save(item);
        return itemMapper.toResponse(savedItem);
    }

    public ItemResponse getItemById(String id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));
        return itemMapper.toResponse(item);
    }

    public List<ItemResponse> getAllItems() {
        return itemRepository.findAll().stream()
                .map(itemMapper::toResponse)
                .collect(Collectors.toList());
    }

    public ItemResponse updateItem(String id, UpdateItemRequest request) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));

        if (request.getName() != null)
            item.setName(request.getName());
        if (request.getDescription() != null)
            item.setDescription(request.getDescription());
        if (request.getCategory() != null)
            item.setCategory(request.getCategory());
        if (request.getQuantity() != null)
            item.setQuantity(request.getQuantity());
        if (request.getAttributes() != null)
            item.getAttributes().putAll(request.getAttributes());

        Item savedItem = itemRepository.save(item);
        return itemMapper.toResponse(savedItem);
    }

    public void deleteItem(String id) {
        if (!itemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Item not found with id: " + id);
        }
        itemRepository.deleteById(id);
    }

    /**
     * Dynamic filtering using MongoTemplate + Criteria for flexible queries.
     */
    public List<ItemResponse> filterItems(ItemFilterRequest filter) {
        Query query = new Query();

        if (StringUtils.hasText(filter.getName())) {
            query.addCriteria(Criteria.where("name")
                    .regex(filter.getName(), "i"));
        }
        if (StringUtils.hasText(filter.getCategory())) {
            query.addCriteria(Criteria.where("category").is(filter.getCategory()));
        }
        if (filter.getStartDate() != null && filter.getEndDate() != null) {
            query.addCriteria(Criteria.where("createdAt")
                    .gte(filter.getStartDate())
                    .lte(filter.getEndDate()));
        } else if (filter.getStartDate() != null) {
            query.addCriteria(Criteria.where("createdAt")
                    .gte(filter.getStartDate()));
        } else if (filter.getEndDate() != null) {
            query.addCriteria(Criteria.where("createdAt")
                    .lte(filter.getEndDate()));
        }

        return mongoTemplate.find(query, Item.class).stream()
                .map(itemMapper::toResponse)
                .collect(Collectors.toList());
    }
}
