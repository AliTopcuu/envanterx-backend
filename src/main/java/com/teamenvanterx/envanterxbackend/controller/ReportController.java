package com.teamenvanterx.envanterxbackend.controller;

import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.model.StockMovement; 
import com.teamenvanterx.envanterxbackend.repository.StockMovementRepository; 
import com.teamenvanterx.envanterxbackend.service.ProductService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime; 
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports") 
@CrossOrigin 
public class ReportController {

    private final ProductService productService;
    private final StockMovementRepository movementRepository; 
    
    public ReportController(ProductService productService, StockMovementRepository movementRepository) {
        this.productService = productService;
        this.movementRepository = movementRepository;
    }

    
    @GetMapping("/low-stock")
    public List<Product> getLowStockProducts() {
        return productService.getLowStockProducts();
    }

    
    @GetMapping("/total-value")
    public Map<String, Double> getTotalStockValue() {
        Map<String, Double> response = new HashMap<>();
        response.put("totalValue", productService.getTotalStockValue());
        return response;
    }

   
    @GetMapping("/movements")
    public List<StockMovement> getLastWeekMovements() {
        
        LocalDateTime oneWeekAgo = LocalDateTime.now().minusDays(7);
        
        
        return movementRepository.findByCreatedAtAfterOrderByCreatedAtDesc(oneWeekAgo);
    }
}