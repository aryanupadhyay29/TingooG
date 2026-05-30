package com.example.TingooG.controller;

import com.example.TingooG.dto.UrlStatsResponse;
import com.example.TingooG.exception.AliasAlreadyExitsException;
import com.example.TingooG.exception.UrlNotFoundException;
import com.example.TingooG.service.UrlShortnerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {

    private final UrlShortnerService urlShortnerService;

    public PageController(UrlShortnerService urlShortnerService){
        this.urlShortnerService = urlShortnerService;
    }
    @GetMapping("/")
    public String indexPage(){
        return "index";
    }
    @PostMapping("/shorten-web")
    public String handleShortenForm(@RequestParam("longUrl") String longUrl, @RequestParam(name = "customAlias", required = false) String customAlias,
                                    Model model  ){
        model.addAttribute("originalUrl", longUrl);
        try {
            String shortCode = urlShortnerService.shortenurl(longUrl, customAlias , null);

            String shortUrl = "http://localhost:8080/" + shortCode;
            model.addAttribute("shortUrlResult", shortUrl);
        } catch (AliasAlreadyExitsException e) {
            // index.html expects the attribute name 'aliasError' (lowercase)
            model.addAttribute("aliasError", "Error shortening URL: " + e.getMessage());
        }

        return "index";
    }
    @PostMapping("/check-stats")
    public String handleCheckStatsForm(@RequestParam("checkShortCode") String shortCode, Model model){
        try {
            UrlStatsResponse stats = urlShortnerService.getStats(shortCode);

            model.addAttribute("urlStats", stats);
        } catch (UrlNotFoundException e) {

            model.addAttribute("statsError", "Statistics not found for short code: " + shortCode);
        }
        return "index";
    }
}
