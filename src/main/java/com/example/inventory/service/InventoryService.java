package com.example.inventory.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.inventory.dto.ItemDto;
import com.example.inventory.model.Item;
import com.example.inventory.repository.ItemRepository;

@Service
public class InventoryService {
    private final ItemRepository repo = new ItemRepository();
    private final AuditService auditService;

    public InventoryService(AuditService auditService) {
        this.auditService = auditService;
    }

    public List<Item> list() {
        return repo.findAll();
    }

    public Item create(ItemDto dto) {
        // Prevent duplicate SKU
        Optional.ofNullable(dto.getSku()).ifPresent(sku -> {
            if (repo.skuExists(sku)) throw new IllegalArgumentException("SKU already exists: " + sku);
        });

        Item item = new Item();
        item.setName(dto.getName());
        item.setSku(dto.getSku());
        item.setCategory(dto.getCategory());
        item.setQuantity(dto.getQuantity() == null ? 0 : dto.getQuantity());
        item.setSupplier(dto.getSupplier());
        item.setPrice(dto.getPrice() == null ? BigDecimal.ZERO : dto.getPrice());
        item.setLocation(dto.getLocation());
        item.setCreatedAt(Instant.now());
        item.setUpdatedAt(item.getCreatedAt());

        repo.save(item);
        auditService.record(new AuditEntry(item.getId(), "CREATE", "Created item SKU=" + item.getSku()));
        return item;
    }

    public Item update(UUID id, ItemDto dto) {
        Item item = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Item not found: " + id));

        // If SKU changed, ensure uniqueness
        if (dto.getSku() != null && !dto.getSku().equals(item.getSku())) {
            if (repo.skuExists(dto.getSku())) throw new IllegalArgumentException("SKU already exists: " + dto.getSku());
            item.setSku(dto.getSku());
        }

        if (dto.getName() != null) item.setName(dto.getName());
        if (dto.getCategory() != null) item.setCategory(dto.getCategory());
        if (dto.getQuantity() != null) item.setQuantity(dto.getQuantity());
        if (dto.getSupplier() != null) item.setSupplier(dto.getSupplier());
        if (dto.getPrice() != null) item.setPrice(dto.getPrice());
        if (dto.getLocation() != null) item.setLocation(dto.getLocation());

        item.setUpdatedAt(Instant.now());
        repo.save(item);
        auditService.record(new AuditEntry(item.getId(), "UPDATE", "Updated item"));
        return item;
    }

    public void delete(UUID id) {
        Item item = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Item not found: " + id));
        repo.delete(id);
        auditService.record(new AuditEntry(id, "DELETE", "Deleted item SKU=" + item.getSku()));
    }

    public Optional<Item> get(UUID id) {
        return repo.findById(id);
    }
}
