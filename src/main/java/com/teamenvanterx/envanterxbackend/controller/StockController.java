package com.teamenvanterx.envanterxbackend.controller;

import com.teamenvanterx.envanterxbackend.dto.StockRequest;
import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock") // Adres: /api/stock
@CrossOrigin // H'nin arayüzünün bağlanabilmesi için
public class StockController {

    private final ProductService productService;

    public StockController(ProductService productService) {
        this.productService = productService;
    }

    // POST /api/stock/sell (Satış yap ve stoğu düşür)
    @PostMapping("/sell")
    public ResponseEntity<?> sellProduct(@RequestBody StockRequest request) {
        // try-catch: Service katmanında "Yetersiz Stok" hatası fırlatmıştık.
        // O hatayı burada yakalayıp H'ye (Frontend) düzgün bir mesaj yollamalıyız.
        try {
            Product updatedProduct = productService.sellProduct(request.getProductId(), request.getQuantity());
            return ResponseEntity.ok(updatedProduct); // Başarılıysa 200 OK ve güncel ürün
        } catch (RuntimeException e) {
            // Hata olursa (örn: "Yetersiz Stok!"), H'ye 400 Bad Request yolla
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // POST /api/stock/purchase (Alım yap ve stoğu artır)
    @PostMapping("/purchase")
    public ResponseEntity<Product> purchaseProduct(@RequestBody StockRequest request) {
        // Alım işleminde (şimdilik) hata beklemediğimiz için try-catch yok
        Product updatedProduct = productService.purchaseProduct(request.getProductId(), request.getQuantity());
        return ResponseEntity.ok(updatedProduct);
    }
}