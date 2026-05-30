package com.example.TingooG.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.URL;

public record ShortenUrlRequest(
    @NotEmpty(message = "URL cannot be empty")
    @URL(message = "A valid URL format is required")
    String url,
    String customAlias,
    @Min(value = 1, message = "Expiration time must be at least 1 hour")
    Integer hoursToExpire
){
}
