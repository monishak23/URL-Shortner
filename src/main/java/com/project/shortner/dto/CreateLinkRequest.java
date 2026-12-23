package com.project.shortner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateLinkRequest(
        @NotBlank(message = "destination is required")
        @Size(max = 2048, message = "destination is too long")
        String destination,

        @Pattern(regexp = "^[a-zA-Z0-9_-]{3,32}$",
        message = "customCode must be 3-32 characters: letters, digits, - or _")
        String customCode) {}
