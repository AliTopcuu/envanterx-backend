package com.teamenvanterx.envanterxbackend.dto;


import lombok.Data;

@Data 
public class ProductUpdateRequest {
    
    // H (Frontend) tarafından 'güncellenebilen' alanlar:
    private String name;
    private double unitCost;
    private int alertThreshold;
    private int stockQuantity;
    private String imageUrl;
    // private ProductCategory category; <-- SİLİNDİ
    
}