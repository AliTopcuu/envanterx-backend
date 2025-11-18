package com.teamenvanterx.envanterxbackend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.util.List;


import com.teamenvanterx.envanterxbackend.model.ProductCategory; 

@Data
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;
    
    private int stockQuantity; 

    private double unitCost; 

    private int alertThreshold; 
    
    @Column(name = "image_url", length = 512) 
    private String imageUrl;

    // YENİ EKLENEN KATEGORİ ALANI
    @Enumerated(EnumType.STRING) // Enum'ı veritabanına metin olarak kaydet
    @Column(nullable = false)
    private ProductCategory category; 
    
    // JSON döngüsünü engeller
    @JsonIgnore
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StockMovement> movements; 
}