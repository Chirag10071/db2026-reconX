# ReconX – C4 Component Diagram

```mermaid
C4Component
title C4 Component — ReconX API

Container_Ext(ui, "Recon UI", "React")
ContainerDb_Ext(db, "PostgreSQL", "Stores trades, breaks and audit logs")
ContainerQueue_Ext(kafka, "Kafka", "Event Streaming")

Container_Boundary(api, "ReconX API") {

    Component(authController, "AuthController", "Spring REST", "Authentication endpoints")
    Component(tradeController, "TradeController", "Spring REST", "Trade CRUD")
    Component(reconController, "ReconController", "Spring REST", "Reconciliation endpoints")
    Component(auditController, "AuditController", "Spring REST", "Audit endpoints")

    Component(jwtFilter, "JwtAuthFilter", "Spring Security", "Validates JWT")
    Component(rbac, "Method Security", "@PreAuthorize", "Role-based access")

    Component(tradeService, "TradeService", "@Service", "Trade lifecycle rules")
    Component(reconService, "ReconciliationService", "@Service", "Trade matching & break detection")
    Component(auditService, "AuditService", "@Service", "Audit logging")

    Component(tradeRepo, "TradeRepository", "JPA Repository", "Trade persistence")
    Component(reconRepo, "ReconBreakRepository", "JPA Repository", "Break persistence")
    Component(auditRepo, "AuditRepository", "JPA Repository", "Audit persistence")

    Component(eventProducer, "TradeEventProducer", "KafkaTemplate", "Publishes trade events")
    Component(eventConsumer, "ReconResultConsumer", "@KafkaListener", "Consumes reconciliation results")
}

Rel(ui, authController, "Login", "HTTPS")
Rel(ui, tradeController, "Manage trades", "HTTPS + JWT")
Rel(ui, reconController, "View reconciliation", "HTTPS + JWT")
Rel(ui, auditController, "View audit logs", "HTTPS + JWT")

Rel(authController, jwtFilter, "Uses")
Rel(jwtFilter, rbac, "Sets SecurityContext")

Rel(tradeController, tradeService, "Calls")
Rel(reconController, reconService, "Calls")
Rel(auditController, auditService, "Calls")

Rel(tradeService, tradeRepo, "Reads/Writes")
Rel(reconService, reconRepo, "Reads/Writes")
Rel(auditService, auditRepo, "Reads")

Rel(tradeRepo, db, "JDBC")
Rel(reconRepo, db, "JDBC")
Rel(auditRepo, db, "JDBC")

Rel(tradeService, eventProducer, "Publishes")
Rel(eventProducer, kafka, "Trade Events")

Rel(eventConsumer, kafka, "Consumes")
Rel(eventConsumer, reconService, "Updates Results")
```