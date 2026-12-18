package com.pos.backend;

public final class Records {
    private Records() {}

    public record AccountProfile(long id, String username, String role) {}

    public record UsernameRequest(String username) {}
}
