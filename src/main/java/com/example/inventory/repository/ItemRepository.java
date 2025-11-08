package com.example.inventory.repository;

import com.example.inventory.model.Item;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory repository. SKU is unique.
 */
public class ItemRepository {
    private final Map<UUID, Item> store = new ConcurrentHashMap<>();
    private final Map<String, UUID> skuIndex = new ConcurrentHashMap<>();

    public List<Item> findAll() {
        return new ArrayList<>(store.values());
    }

    public Optional<Item> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    public Optional<Item> findBySku(String sku) {
        UUID id = skuIndex.get(sku);
        if (id == null) return Optional.empty();
        return findById(id);
    }

    public Item save(Item item) {
        store.put(item.getId(), item);
        if (item.getSku() != null) skuIndex.put(item.getSku(), item.getId());
        return item;
    }

    public void delete(UUID id) {
        Item removed = store.remove(id);
        if (removed != null && removed.getSku() != null) {
            skuIndex.remove(removed.getSku());
        }
    }

    public boolean skuExists(String sku) {
        return skuIndex.containsKey(sku);
    }
}
