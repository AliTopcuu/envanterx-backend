package com.teamenvanterx.envanterxbackend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // BU SATIRI EKLEYİN (BackReference yerine)
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // DEĞİŞİKLİK BURADA:
    @ManyToOne(fetch = FetchType.EAGER) // LAZY yerine EAGER yaptık (Veriyi hemen getirsin)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties("movements") // BackReference yerine bunu kullanıyoruz. 
    // Anlamı: "Product'ı getir ama içindeki 'movements' listesini getirme."
    private Product product;

    @Column(nullable = false)
    private int quantity; 

    @Column(nullable = false)
    private String type; 

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}