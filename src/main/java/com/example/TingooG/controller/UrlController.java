package com.example.TingooG.controller;

import com.example.TingooG.dto.ShortenUrlRequest;
import com.example.TingooG.dto.ShortenUrlResponse;
import com.example.TingooG.dto.UrlStatsResponse;
import com.example.TingooG.service.UrlShortnerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/url")
public class UrlController {
    private final UrlShortnerService urlShortnerService;

    public UrlController(UrlShortnerService urlShortnerService){
        this.urlShortnerService = urlShortnerService;
    }
    @PostMapping("/shorten")
    public ResponseEntity<ShortenUrlResponse> shortenUrl(@Valid @RequestBody  ShortenUrlRequest request){
        String shortCode = urlShortnerService.shortenurl(request.url() , request.customAlias() , request.hoursToExpire());

        String fullShortUrl = "http://localhost:8080/"+ shortCode;

        ShortenUrlResponse response = new ShortenUrlResponse(fullShortUrl);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode){
        String originalUrl = urlShortnerService.getOriginalUrlAndIncrementClicks(shortCode);



        return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(originalUrl)).build();
    }
    @GetMapping("/stats/{shortCode}")
    public ResponseEntity<UrlStatsResponse> getUrlStats(@PathVariable String shortCode){
        UrlStatsResponse stats = urlShortnerService.getStats(shortCode);
        return ResponseEntity.ok(stats);
    }
}
