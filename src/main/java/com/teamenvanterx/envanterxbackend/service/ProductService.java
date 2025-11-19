package com.teamenvanterx.envanterxbackend.service;

import com.teamenvanterx.envanterxbackend.dto.ProductCreateRequest;
import com.teamenvanterx.envanterxbackend.dto.ProductUpdateRequest;
import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.model.StockMovement;
import com.teamenvanterx.envanterxbackend.model.User; // YENİ IMPORT
import com.teamenvanterx.envanterxbackend.repository.ProductRepository;
import com.teamenvanterx.envanterxbackend.repository.StockMovementRepository;
import com.teamenvanterx.envanterxbackend.repository.UserRepository; // YENİ IMPORT
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;
    private final UserRepository userRepository; // YENİ: Kullanıcı verisi için

    // Constructor güncellendi: UserRepository eklendi
    public ProductService(ProductRepository productRepository, 
                          StockMovementRepository stockMovementRepository,
                          UserRepository userRepository) {
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.userRepository = userRepository;
    }

    // --- TEMEL CRUD İŞLEMLERİ ---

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
            stockMovementRepository.save(movement);
            product.setStockQuantity(request.getStockQuantity());
        }

        return productRepository.save(product);
    }
    
    public void deleteProduct(Integer productId) {
        productRepository.deleteById(productId);
    }

    // --- GÜNCELLENEN STOK GÜNCELLEME ALGORİTMASI ---
    
    @Transactional
    // YENİ PARAMETRE: Integer userId (Satın alan kişi/şirket ID'si)
    // Eğer userId null gelirse, anonim satış gibi işlem görür.
    public Product sellProduct(Integer productId, int quantityToSell, Integer userId) {
        Product product = getProductById(productId);

        if (product.getStockQuantity() < quantityToSell) {
            throw new RuntimeException("Yetersiz stok! Mevcut stok: " + product.getStockQuantity());
        }

        // YENİ: Kullanıcıyı Bulma
        User buyer = null;
        if (userId != null) {
            buyer = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı ID: " + userId));
        }

        // Stok Düşürme
        product.setStockQuantity(product.getStockQuantity() - quantityToSell);
        Product updatedProduct = productRepository.save(product);

        // Hareketi Kaydetme
        StockMovement movement = new StockMovement();
        movement.setProduct(updatedProduct);
        movement.setUser(buyer); // YENİ: Hareketi kullanıcıyla ilişkilendir
        movement.setQuantity(-quantityToSell);
        movement.setType("SATIS");
        stockMovementRepository.save(movement);

        return updatedProduct;
    }
    
    @Transactional
    public Product purchaseProduct(Integer productId, int quantityToPurchase) {
        Product product = getProductById(productId);
        
        product.setStockQuantity(product.getStockQuantity() + quantityToPurchase);
        Product updatedProduct = productRepository.save(product);

        StockMovement movement = new StockMovement();
        movement.setProduct(updatedProduct);
        movement.setQuantity(quantityToPurchase);
        movement.setType("SATIN_ALMA");
        stockMovementRepository.save(movement);

        return updatedProduct;
    }
    
    // --- RAPORLAMA SERVİSLERİ ---
    
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }
    
    public double getTotalStockValue() {
        Double totalValue = productRepository.getTotalStockValue();
        return (totalValue != null) ? totalValue : 0.0;
    }
}