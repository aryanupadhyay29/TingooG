package com.example.TingooG.controller;

import com.example.TingooG.service.UrlShortnerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class RedirectController {
    private final UrlShortnerService urlShortnerService;

    public RedirectController(UrlShortnerService urlShortnerService) {
        this.urlShortnerService = urlShortnerService;
    }

    // Handle root-level short codes like: http://localhost:8080/{shortCode}
      // Restrict to base62 characters to avoid catching other application paths (e.g., /health)
    @GetMapping("/{shortCode:[0-9A-Za-z]+}")
    public ResponseEntity<Void> redirectToOriginal(@PathVariable String shortCode) {
        String originalUrl = urlShortnerService.getOriginalUrlAndIncrementClicks(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(originalUrl)).build();
    }
}

