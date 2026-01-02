package com.example.pricing.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Random;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    private final Random random = new Random();

    @GetMapping("/{bookId}")
    public PricingResponse getPrice(@PathVariable Long bookId) {
        // Simuler un calcul de prix avec un délai aléatoire
        try {
            Thread.sleep(50 + random.nextInt(100)); // 50-150ms
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Prix entre 5.0 et 50.0
        double price = 5.0 + (50.0 - 5.0) * random.nextDouble();
        
        return new PricingResponse(bookId, price);
    }

    public static class PricingResponse {
        private Long bookId;
        private Double price;

        public PricingResponse() {}

        public PricingResponse(Long bookId, Double price) {
            this.bookId = bookId;
            this.price = price;
        }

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
