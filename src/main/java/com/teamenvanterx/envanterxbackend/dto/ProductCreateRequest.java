package com.teamenvanterx.envanterxbackend.dto;

import com.teamenvanterx.envanterxbackend.model.ProductCategory; // <-- YENİ EKLENDİ
import lombok.Data;

@Data 
public class ProductCreateRequest {
    
    // H (Frontend) tarafından 'girilebilen' alanlar:
    private String name;
    private int stockQuantity;
    private double unitCost;
    private int alertThreshold;
    private String imageUrl;
    
    // YENİ ALAN: Kategori
    private ProductCategory category; 
    
}