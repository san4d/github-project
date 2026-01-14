package xyz.sanfordtech.branch.profile_api.dtos;

import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.annotation.Nullable;

public record ProfileDto(
    String userName,
    String displayName,
    String avatar,
    @Nullable String geoLocation,
    @Nullable String email,
    String url,
    @JsonFormat(pattern = "EEE, dd MMM yyyy HH:mm:ss 'GMT'", timezone = "GMT") 
    Instant createdAt,
    List<ProfileRepoDto> repos
) {
    public static record ProfileRepoDto(
        String name,
        String url
    ) {}
}