package com.codivora.education.hld.apidesign.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateTweetRequest(
    @NotBlank(message = "text must not be blank")
        @Size(max = 280, message = "text must be at most 280 characters")
        String text,
    List<String> mediaIds) {}
