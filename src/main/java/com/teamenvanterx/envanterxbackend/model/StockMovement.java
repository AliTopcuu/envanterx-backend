package com.teamenvanterx.envanterxbackend.model;
import com.teamenvanterx.envanterxbackend.model.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.ZoneId; // Yeni
import java.time.ZonedDateTime; // Yeni

@Data
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnoreProperties("movements")
    private Product product;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id") // Veritabanında 'user_id' sütunu oluşacak
    private User user;

    @Column(nullable = false)
    private int quantity; 

    @Column(nullable = false)
    private String type; 

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
       
        createdAt = ZonedDateTime.now(ZoneId.of("Europe/Istanbul  ")).toLocalDateTime();
    }
}