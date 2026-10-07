package fr.wayrift.groups.domain;

public final class GroupException extends RuntimeException {
    private final String code;
    public GroupException(String code, String message) { super(message); this.code = code; }
    public String code() { return code; }
}
