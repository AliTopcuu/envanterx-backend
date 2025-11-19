package com.teamenvanterx.envanterxbackend.controller;

import com.teamenvanterx.envanterxbackend.dto.StockRequest;
import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock")
@CrossOrigin
public class StockController {

    private final ProductService productService;

    public StockController(ProductService productService) {
        this.productService = productService;
    }

    // POST /api/stock/sell (Satış yap)
    @PostMapping("/sell")
    public ResponseEntity<?> sellProduct(@RequestBody StockRequest request) {
        try {
            
            Product updatedProduct = productService.sellProduct(
                request.getProductId(), 
                request.getQuantity(),
                request.getUserId() // <-- YENİ PARAMETRE
            );
            return ResponseEntity.ok(updatedProduct);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // POST /api/stock/purchase (Alım yap)
    @PostMapping("/purchase")
    public ResponseEntity<Product> purchaseProduct(@RequestBody StockRequest request) {
        
        Product updatedProduct = productService.purchaseProduct(
            request.getProductId(), 
            request.getQuantity()
        );
        return ResponseEntity.ok(updatedProduct);
    }
}