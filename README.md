# Inventory Management Module (minimal)

This is a minimal Spring Boot project that implements an Inventory Management module with Add, Update, Delete, validation, and an in-memory audit trail.

How to run

1. Ensure you have Java 17 and Maven installed.
2. From the project root (where pom.xml is), run:

```cmd
mvn spring-boot:run
```

Endpoints

- GET  /api/items        -> list items
- POST /api/items        -> create item (JSON body)
- PUT  /api/items/{id}   -> update item
- DELETE /api/items/{id} -> delete item
- GET  /api/items/audit  -> audit records

Notes

This project uses an in-memory repository (not persistent). It's suitable as a starting point. For production, replace the repository with a JPA repository and add authentication, authorization, and integration with ERP/accounting systems.
