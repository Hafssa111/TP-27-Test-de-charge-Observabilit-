package com.example.book.service;

import com.example.book.entity.Book;
import com.example.book.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BookService {
    
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    
    private final BookRepository bookRepository;
    private final PricingService pricingService;
    
    public BookService(BookRepository bookRepository, PricingService pricingService) {
        this.bookRepository = bookRepository;
        this.pricingService = pricingService;
    }
    
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
    
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }
    
    public Book createBook(Book book) {
        logger.info("Création du livre: {}", book.getTitle());
        return bookRepository.save(book);
    }
    
    @Transactional
    public BorrowResponse borrowBook(Long bookId) {
        logger.info("Tentative d'emprunt du livre {}", bookId);
        
        // Verrouillage pessimiste pour éviter la concurrence
        Optional<Book> bookOpt = bookRepository.findByIdForUpdate(bookId);
        
        if (bookOpt.isEmpty()) {
            throw new RuntimeException("Livre non trouvé avec l'ID: " + bookId);
        }
        
        Book book = bookOpt.get();
        
        if (book.getStock() <= 0) {
            logger.warn("Stock épuisé pour le livre {}", bookId);
            throw new StockEpuiseException("Stock épuisé pour le livre: " + book.getTitle());
        }
        
        // Décrémenter le stock
        book.setStock(book.getStock() - 1);
        bookRepository.save(book);
        
        logger.info("Emprunt réussi pour le livre {}, stock restant: {}", bookId, book.getStock());
        
        // Obtenir le prix (avec fallback si pricing-service indisponible)
        Double price = pricingService.getPrice(bookId);
        
        return new BorrowResponse(
            book.getId(),
            book.getTitle(),
            book.getStock(),
            price
        );
    }
    
    public static class BorrowResponse {
        private Long bookId;
        private String title;
        private Integer stockLeft;
        private Double price;
        
        public BorrowResponse() {}
        
        public BorrowResponse(Long bookId, String title, Integer stockLeft, Double price) {
            this.bookId = bookId;
            this.title = title;
            this.stockLeft = stockLeft;
            this.price = price;
        }
        
        public Long getBookId() {
            return bookId;
        }
        
        public void setBookId(Long bookId) {
            this.bookId = bookId;
        }
        
        public String getTitle() {
            return title;
        }
        
        public void setTitle(String title) {
            this.title = title;
        }
        
        public Integer getStockLeft() {
            return stockLeft;
        }
        
        public void setStockLeft(Integer stockLeft) {
            this.stockLeft = stockLeft;
        }
        
        public Double getPrice() {
            return price;
        }
        
        public void setPrice(Double price) {
            this.price = price;
        }
    }
    
    public static class StockEpuiseException extends RuntimeException {
        public StockEpuiseException(String message) {
            super(message);
        }
    }
}
