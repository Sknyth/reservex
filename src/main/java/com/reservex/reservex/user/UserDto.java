package com.reservex.reservex.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record UserDto(
        @NotNull UUID id,
        @NotBlank @Email String email,
        @NotBlank @JsonProperty("first_name") String firstName,
        @NotBlank @JsonProperty("last_name") String lastName,
        boolean enabled,
        @NotNull Instant createdAt,
        @NotNull Instant updatedAt
) {}
