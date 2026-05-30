package com.example.TingooG.service;

import com.example.TingooG.dto.UrlStatsResponse;
import com.example.TingooG.exception.AliasAlreadyExitsException;
import com.example.TingooG.exception.UrlNotFoundException;
import com.example.TingooG.model.UrlMapping;
import com.example.TingooG.repository.UrlMappingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UrlShortnerService {
    private final UrlMappingRepository urlMappingRepository;

    private static final String BASE62_CHARS = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ" ;

    public UrlShortnerService(UrlMappingRepository urlMappingRepository) {
        this.urlMappingRepository = urlMappingRepository;
    }
    @Transactional
    public String shortenurl(String originalUrl , String customAlias , Integer hoursToExpire){

        if(StringUtils.hasText(customAlias)){
            Optional<UrlMapping> existingMapping = urlMappingRepository.findByShortCode(customAlias);
            if(existingMapping.isPresent()){
                throw new AliasAlreadyExitsException("Custom alias already in use: " + customAlias);
            }
            UrlMapping urlMapping = new UrlMapping();
            urlMapping.setOriginalUrl(originalUrl);
            urlMapping.setCreationDate(LocalDateTime.now());
            urlMapping.setShortCode(customAlias);

            if(hoursToExpire != null && hoursToExpire > 0){
                urlMapping.setExpirationDate(LocalDateTime.now().plusHours(hoursToExpire));
            }

            urlMappingRepository.save(urlMapping);
            return customAlias;
        }
        else {
            UrlMapping urlMapping = new UrlMapping();
            urlMapping.setOriginalUrl(originalUrl);
            urlMapping.setCreationDate(LocalDateTime.now());

            if(hoursToExpire != null && hoursToExpire > 0){
                urlMapping.setExpirationDate(LocalDateTime.now().plusHours(hoursToExpire));
            }

            UrlMapping savedEntity = urlMappingRepository.save(urlMapping);

            String shortCode = encodeBase62(savedEntity.getId());
            savedEntity.setShortCode(shortCode);

            urlMappingRepository.save(savedEntity);

            return shortCode;
        }
    }
    @Transactional
    public String getOriginalUrlAndIncrementClicks(String shortCode){
        UrlMapping urlMapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL not found for short code: " + shortCode ));

            if(urlMapping.getExpirationDate() != null && urlMapping.getExpirationDate().isBefore(LocalDateTime.now())){
                throw new UrlNotFoundException("URL expired for short code: " + shortCode);
            }
            urlMapping.setClickCount(urlMapping.getClickCount() + 1);
            urlMappingRepository.save(urlMapping);

            return urlMapping.getOriginalUrl();
    }
    public UrlStatsResponse getStats(String shortCode){
        UrlMapping urlMapping = urlMappingRepository.findByShortCode(shortCode).orElseThrow(()-> new UrlNotFoundException("URL not found for short code: " + shortCode));

        String fullShortUrl = "http://localhost:8080/" + urlMapping.getShortCode();
        return new UrlStatsResponse(urlMapping.getOriginalUrl(),
                fullShortUrl,
                urlMapping.getCreationDate(),
                urlMapping.getClickCount());
    }

    private String encodeBase62(Long number) {
        if(number == 0){
            return String.valueOf(BASE62_CHARS.charAt(0));
        }
        StringBuilder sb = new StringBuilder();
        long num = number;
        while(num > 0 ){
            int remainder = (int)(num % 62);
            sb.append(BASE62_CHARS.charAt(remainder));
            num /= 62;
        }
        return sb.reverse().toString();
    }

}
