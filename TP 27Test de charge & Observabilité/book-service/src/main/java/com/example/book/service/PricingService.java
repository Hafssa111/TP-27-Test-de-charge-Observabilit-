package com.example.book.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PricingService {
    
    private static final Logger logger = LoggerFactory.getLogger(PricingService.class);
    
    @Value("${pricing.service.url:http://localhost:8082}")
    private String pricingServiceUrl;
    
    private final RestTemplate restTemplate;
    
    public PricingService() {
        this.restTemplate = new RestTemplate();
    }
    
    @Retry(name = "pricingService", fallbackMethod = "getPriceFallback")
    @CircuitBreaker(name = "pricingService", fallbackMethod = "getPriceFallback")
    public Double getPrice(Long bookId) {
        logger.info("Appel au pricing-service pour le livre {}", bookId);
        
        String url = pricingServiceUrl + "/api/pricing/" + bookId;
        try {
            PricingResponse response = restTemplate.getForObject(url, PricingResponse.class);
            if (response != null) {
                logger.info("Prix obtenu du pricing-service: {}", response.getPrice());
                return round(response.getPrice(), 2);
            }
        } catch (Exception e) {
            logger.error("Erreur lors de l'appel au pricing-service: {}", e.getMessage());
            throw e;
        }
        
        throw new RuntimeException("Impossible d'obtenir le prix");
    }
    
    public Double getPriceFallback(Long bookId, Exception exception) {
        logger.warn("Fallback activé pour le livre {} - erreur: {}", bookId, exception.getMessage());
        return 0.0; // Prix par défaut quand le service est indisponible
    }
    
    private Double round(Double value, int places) {
        if (value == null) return null;
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
    
    public static class PricingResponse {
        private Long bookId;
        private Double price;
        
        public Long getBookId() {
            return bookId;
        }
        
        public void setBookId(Long bookId) {
            this.bookId = bookId;
        }
        
        public Double getPrice() {
            return price;
        }
        
        public void setPrice(Double price) {
            this.price = price;
        }
    }
}
