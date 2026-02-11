package com.api.StorageManagement.StorageManagement.repository;

import com.api.StorageManagement.StorageManagement.document.Item;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ItemRepository extends MongoRepository<Item, String> {

    List<Item> findByCategory(String category);

    List<Item> findByCreatedBy(Long userId);

    List<Item> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    List<Item> findByNameContainingIgnoreCase(String name);
}
