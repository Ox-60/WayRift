package fr.wayrift.groups.domain;

import java.util.UUID;

public record GroupInvitation(UUID targetId, String targetName, UUID inviterId, MemberKind kind, long expiresAt) {}
