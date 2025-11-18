package com.teamenvanterx.envanterxbackend.dto;

import com.teamenvanterx.envanterxbackend.model.ProductCategory; // <-- YENİ EKLENDİ
import lombok.Data;

@Data 
public class ProductUpdateRequest {
    
    // H (Frontend) tarafından 'güncellenebilen' alanlar:
    private String name;
    private double unitCost;
    private int alertThreshold;
    private int stockQuantity;
    private String imageUrl;
    
    // YENİ ALAN: Kategori
    private ProductCategory category;
    
}