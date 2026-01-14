package xyz.sanfordtech.branch.github_adapter.responses;

import java.time.Instant;

import jakarta.annotation.Nullable;

public record GhUserResponse(
    String login,
    @Nullable String name,
    String avatarUrl,
    @Nullable String location,
    @Nullable String email,
    String url,
    Instant createdAt
) {}
