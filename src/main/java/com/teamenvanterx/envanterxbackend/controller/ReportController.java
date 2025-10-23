package com.teamenvanterx.envanterxbackend.controller;

import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.service.ProductService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports") // Adres: /api/reports
@CrossOrigin // H'nin arayüzünün bağlanabilmesi için
public class ReportController {

    private final ProductService productService;

    public ReportController(ProductService productService) {
        this.productService = productService;
    }

    // GET /api/reports/low-stock (Eşik altı ürünleri getir)
    @GetMapping("/low-stock")
    public List<Product> getLowStockProducts() {
        return productService.getLowStockProducts();
    }

    // GET /api/reports/total-value (Tüm envanterin toplam maliyetini getir)
    @GetMapping("/total-value")
    public Map<String, Double> getTotalStockValue() {
        // H'nin (Frontend) veriyi kolay işlemesi için "totalValue: 150000.0"
        // şeklinde bir JSON yolluyoruz.
        Map<String, Double> response = new HashMap<>();
        response.put("totalValue", productService.getTotalStockValue());
        return response;
    }
}