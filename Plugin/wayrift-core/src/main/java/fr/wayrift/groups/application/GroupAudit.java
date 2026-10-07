package fr.wayrift.groups.application;

import java.util.UUID;

public record GroupAudit(UUID operationId, UUID actorId, String action, long occurredAt) {}
