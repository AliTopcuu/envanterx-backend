package com.teamenvanterx.envanterxbackend.service;

import com.teamenvanterx.envanterxbackend.dto.ProductCreateRequest;
import com.teamenvanterx.envanterxbackend.dto.ProductUpdateRequest;
import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.model.StockMovement;
import com.teamenvanterx.envanterxbackend.repository.ProductRepository;
import com.teamenvanterx.envanterxbackend.repository.StockMovementRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public ProductService(ProductRepository productRepository, StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    // --- YARDIMCI METOT: Şu an giriş yapmış kullanıcının adını getir ---
    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Integer productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Ürün bulunamadı: " + productId));
    }

    public Product createProduct(ProductCreateRequest request) {
        Product newProduct = new Product();
        newProduct.setName(request.getName());
        newProduct.setStockQuantity(request.getStockQuantity());
        newProduct.setUnitCost(request.getUnitCost());
        newProduct.setAlertThreshold(request.getAlertThreshold());
        newProduct.setImageUrl(request.getImageUrl());
        return productRepository.save(newProduct);
    }
    
    @Transactional
    public Product updateProduct(Integer productId, ProductUpdateRequest request) {
        Product product = getProductById(productId);
        product.setName(request.getName());
        product.setUnitCost(request.getUnitCost());
        product.setAlertThreshold(request.getAlertThreshold());
        product.setImageUrl(request.getImageUrl());

        if (product.getStockQuantity() != request.getStockQuantity()) {
            int fark = request.getStockQuantity() - product.getStockQuantity(); 
            StockMovement movement = new StockMovement();
            movement.setProduct(product);
            movement.setQuantity(fark); 
            movement.setType("MANUEL_DUZELTME");
            
            // [YENİ] İmzayı atıyoruz
            movement.setCreatedBy(getCurrentUsername());

            stockMovementRepository.save(movement);
            product.setStockQuantity(request.getStockQuantity());
        }
        return productRepository.save(product);
    }
    
    public void deleteProduct(Integer productId) {
        productRepository.deleteById(productId);
    }

    @Transactional
    public Product sellProduct(Integer productId, int quantityToSell) {
        return sellProduct(productId, quantityToSell, null, null);
    }

    @Transactional
    public Product sellProduct(Integer productId, int quantityToSell, String counterparty, String note) {
        Product product = getProductById(productId);
        if (product.getStockQuantity() < quantityToSell) {
            throw new RuntimeException("Yetersiz stok! Mevcut stok: " + product.getStockQuantity());
        }
        product.setStockQuantity(product.getStockQuantity() - quantityToSell);
        Product updatedProduct = productRepository.save(product);

        StockMovement movement = new StockMovement();
        movement.setProduct(updatedProduct);
        movement.setQuantity(-quantityToSell); 
        movement.setType("SATIS");

        movement.setCreatedBy(getCurrentUsername());
        movement.setCounterparty(counterparty);
        movement.setNote(note);

        stockMovementRepository.save(movement);
        return updatedProduct;
    }
    
    @Transactional
    public Product purchaseProduct(Integer productId, int quantityToPurchase) {
        return purchaseProduct(productId, quantityToPurchase, null, null);
    }

    @Transactional
    public Product purchaseProduct(Integer productId, int quantityToPurchase, String counterparty, String note) {
        Product product = getProductById(productId);
        product.setStockQuantity(product.getStockQuantity() + quantityToPurchase);
        Product updatedProduct = productRepository.save(product);

        StockMovement movement = new StockMovement();
        movement.setProduct(updatedProduct);
        movement.setQuantity(quantityToPurchase); 
        movement.setType("SATIN_ALMA");

        movement.setCreatedBy(getCurrentUsername());
        movement.setCounterparty(counterparty);
        movement.setNote(note);

        stockMovementRepository.save(movement);
        return updatedProduct;
    }
    
    
    
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }
    
    public double getTotalStockValue() {
        Double totalValue = productRepository.getTotalStockValue();
        return (totalValue != null) ? totalValue : 0.0;
    }

   
    // Admin ise hepsini, User ise sadece kendininkini getirir.
    public List<StockMovement> getStockHistory() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        // Rol kontrolü: Kullanıcı ADMIN mi?
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(r -> r.getAuthority().equals("ROLE_ADMIN") || r.getAuthority().equals("ADMIN"));

        if (isAdmin) {
            // Admin her şeyi görür (Tarihe göre sıralı)
            return stockMovementRepository.findAllByOrderByCreatedAtDesc();
        } else {
            // User/Operator sadece kendi yaptıklarını görür
            return stockMovementRepository.findByCreatedByOrderByCreatedAtDesc(username);
        }
    }
}