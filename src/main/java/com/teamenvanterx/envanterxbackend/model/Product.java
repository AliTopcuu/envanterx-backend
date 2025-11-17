package com.teamenvanterx.envanterxbackend.model;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import java.util.List; // Bu satır önemli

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
    
    @JsonManagedReference
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Column(name = "image_url", length = 512)
    private String imageUrl;
    private List<StockMovement> movements;
}