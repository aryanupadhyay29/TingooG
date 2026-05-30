package com.example.TingooG.service;

import com.example.TingooG.repository.UrlMappingRepository;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;

import java.time.LocalDateTime;

@Service
public class CleanupService {
    private static final Logger logger = LoggerFactory.getLogger(CleanupService.class);

    private final UrlMappingRepository urlMappingRepository;

    public CleanupService(UrlMappingRepository urlMappingRepository){
        this.urlMappingRepository = urlMappingRepository;

    }
    @Scheduled(cron = "0 0 1 * * ?")
    public void cleanupExpiredUrls(){
        logger.info("Starting scheduled job: Cleaning up expired URL mappings ... ");

        LocalDateTime now = LocalDateTime.now();
        long deleteCount = urlMappingRepository.deleteByExpirationDateBefore((now));
        if(deleteCount > 0){
            logger.info("Finished scheduled job: Expired URL mappings cleaned up.");
        }else{
            logger.info("Finished scheduled job: No expired URL mappings found.");
        }


    }
}
