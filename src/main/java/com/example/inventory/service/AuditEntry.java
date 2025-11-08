package com.example.inventory.service;

import java.time.Instant;
import java.util.UUID;

public class AuditEntry {
    private final UUID itemId;
    private final String action;
    private final String details;
    private final Instant when;

    public AuditEntry(UUID itemId, String action, String details) {
        this.itemId = itemId;
        this.action = action;
        this.details = details;
        this.when = Instant.now();
    }

    public UUID getItemId() { return itemId; }
    public String getAction() { return action; }
    public String getDetails() { return details; }
    public Instant getWhen() { return when; }
}
