package com.teamenvanterx.envanterxbackend.dto;

import com.teamenvanterx.envanterxbackend.model.ProductCategory;

import lombok.Data;

@Data // Lombok: get/set metotlarını otomatik oluşturur
public class ProductUpdateRequest {
    
    // H (Frontend) tarafından 'güncellenebilen' alanlar:
    private String name;
    private double unitCost;
    private int alertThreshold;
    private int stockQuantity;
    private String imageUrl;
    private ProductCategory category;
   
}