package com.teamenvanterx.envanterxbackend.model;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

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
    @Enumerated(EnumType.STRING) 
@Column(nullable = false)
private ProductCategory category; 
    
    
    @JsonManagedReference
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StockMovement> movements; 
}