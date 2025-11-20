package com.teamenvanterx.envanterxbackend.service;

import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.model.StockMovement;
import com.teamenvanterx.envanterxbackend.repository.ProductRepository;
import com.teamenvanterx.envanterxbackend.repository.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockOperationsTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private ProductService productService;

    // Yardımcı metod: Test sırasında "kim giriş yapmış" gibi davranalım?
    private void mockSecurityContext(String username) {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(username);
        SecurityContextHolder.setContext(securityContext);
    }

    // SENARYO 1: Başarılı Satış İşlemi
    @Test
    void sellProduct_WhenStockIsSufficient_ShouldDecreaseStock() {
        // Hazırlık
        mockSecurityContext("operator_ali");
        
        Product product = new Product();
        product.setId(1);
        product.setName("Laptop");
        product.setStockQuantity(10); // Mevcut stok: 10

        when(productRepository.findById(1)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArguments()[0]);

        // İşlem: 3 tane sat
        Product updatedProduct = productService.sellProduct(1, 3);

        // Kontrol
        assertEquals(7, updatedProduct.getStockQuantity()); // 10 - 3 = 7 kalmalı
        verify(stockMovementRepository).save(any(StockMovement.class)); // Hareket kaydedildi mi?
    }

    // SENARYO 2: Yetersiz Stok Hatası
    @Test
    void sellProduct_WhenStockIsInsufficient_ShouldThrowException() {
        // Hazırlık
        Product product = new Product();
        product.setId(1);
        product.setStockQuantity(2); // Sadece 2 tane var

        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        // İşlem: 5 tane satmaya çalış (Hata vermeli)
        Exception exception = assertThrows(RuntimeException.class, () -> {
            productService.sellProduct(1, 5);
        });

        // Kontrol
        assertEquals("Yetersiz stok! Mevcut stok: 2", exception.getMessage());
        verify(productRepository, never()).save(any()); // Kayıt yapılmamalı
    }

    // SENARYO 3: Başarılı Satın Alma (Stok Ekleme)
    @Test
    void purchaseProduct_ShouldIncreaseStock() {
        // Hazırlık
        mockSecurityContext("admin_veli");

        Product product = new Product();
        product.setId(1);
        product.setStockQuantity(50);

        when(productRepository.findById(1)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(i -> i.getArguments()[0]);

        // İşlem: 20 tane yeni mal geldi
        Product updatedProduct = productService.purchaseProduct(1, 20);

        // Kontrol
        assertEquals(70, updatedProduct.getStockQuantity()); // 50 + 20 = 70 olmalı
    }
}