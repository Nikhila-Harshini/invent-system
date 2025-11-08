package com.example.inventory.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.inventory.dto.ItemDto;
import com.example.inventory.model.Item;
import com.example.inventory.service.AuditService;
import com.example.inventory.service.InventoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/items")
@Validated
public class InventoryController {
    private final InventoryService service;
    private final AuditService auditService;

    public InventoryController(InventoryService service, AuditService auditService) {
        this.service = service;
        this.auditService = auditService;
    }

    @GetMapping
    public List<Item> list() {
        return service.list();
    }

    @PostMapping
    public ResponseEntity<Item> create(@Valid @RequestBody ItemDto dto) {
        Item created = service.create(dto);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Item> update(@PathVariable UUID id, @Valid @RequestBody ItemDto dto) {
        Item updated = service.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/audit")
    public ResponseEntity<Object> audit() {
        return ResponseEntity.ok(auditService.findAll());
    }
}
