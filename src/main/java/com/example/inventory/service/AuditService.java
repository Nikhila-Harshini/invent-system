package com.example.inventory.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final List<AuditEntry> entries = Collections.synchronizedList(new ArrayList<>());

    public void record(AuditEntry entry) {
        entries.add(entry);
    }

    public List<AuditEntry> findAll() {
        synchronized (entries) {
            return new ArrayList<>(entries);
        }
    }
}
