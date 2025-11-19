package com.teamenvanterx.envanterxbackend.dto;

import lombok.Data;

@Data // Lombok: get/set metotlarını otomatik oluşturur
public class ProductCreateRequest {
    
    // H (Frontend) tarafından 'girilebilen' alanlar:
    private String name;
    private int stockQuantity;
    private double unitCost;
    private int alertThreshold;
    private String imageUrl;
    
    // Dikkat et: 'id' ve 'movements' burada YOK.
}