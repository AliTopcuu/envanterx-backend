package com.teamenvanterx.envanterxbackend.service;

import com.teamenvanterx.envanterxbackend.dto.ProductCreateRequest;
import com.teamenvanterx.envanterxbackend.dto.ProductUpdateRequest;
import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.model.StockMovement;
import com.teamenvanterx.envanterxbackend.repository.ProductRepository;
import com.teamenvanterx.envanterxbackend.repository.StockMovementRepository;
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

    // --- TEMEL CRUD İŞLEMLERİ ---

    // Tüm ürünleri getir
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Tek bir ürünü ID ile getir
    public Product getProductById(Integer productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Ürün bulunamadı: " + productId));
    }

    // Yeni bir ürün oluştur
    public Product createProduct(ProductCreateRequest request) {
        Product newProduct = new Product();

        // DTO'dan verileri kopyala
        newProduct.setName(request.getName());
        newProduct.setStockQuantity(request.getStockQuantity());
        newProduct.setUnitCost(request.getUnitCost());
        newProduct.setAlertThreshold(request.getAlertThreshold());
        newProduct.setImageUrl(request.getImageUrl());
        
        // YENİ EKLENTİ: Kategori bilgisini kaydet
        newProduct.setCategory(request.getCategory()); 
        
        return productRepository.save(newProduct);
    }
    
    // Varolan bir ürünü güncelle
    @Transactional
    public Product updateProduct(Integer productId, ProductUpdateRequest request) {
        // 1. Önce ürünü veritabanından bul
        Product product = getProductById(productId);

        // 2. Diğer alanları (isim, maliyet, eşik, resim, kategori) DTO'dan güncelle
        product.setName(request.getName());
        product.setUnitCost(request.getUnitCost());
        product.setAlertThreshold(request.getAlertThreshold());
        product.setImageUrl(request.getImageUrl());
        
        // YENİ EKLENTİ: Kategori bilgisini güncelle
        product.setCategory(request.getCategory()); 
        
        // 3. STOK KONTROLÜ VE HAREKET KAYDI (Mevcut mantık)
        if (product.getStockQuantity() != request.getStockQuantity()) {

            int fark = request.getStockQuantity() - product.getStockQuantity(); 
            
            StockMovement movement = new StockMovement();
            movement.setProduct(product);
            movement.setQuantity(fark);
            movement.setType("MANUEL_DUZELTME"); 

            stockMovementRepository.save(movement);

            product.setStockQuantity(request.getStockQuantity());
        }

        // 5. Ürünün son halini kaydet
        return productRepository.save(product);
    }
    
    // Bir ürünü sil
    public void deleteProduct(Integer productId) {
        productRepository.deleteById(productId);
    }

    // --- STOK GÜNCELLEME ALGORİTMASI (Mevcut Fonksiyonlar) ---
    
    @Transactional
    public Product sellProduct(Integer productId, int quantityToSell) {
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
    
    // --- RAPORLAMA SERVİSLERİ (Mevcut Fonksiyonlar) ---
    
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }
    
    public double getTotalStockValue() {
        Double totalValue = productRepository.getTotalStockValue();
        return (totalValue != null) ? totalValue : 0.0;
    }
}