package com.teamenvanterx.envanterxbackend.dto;

import lombok.Data;

@Data // Lombok: get/set metotlarını otomatik oluşturur
public class ProductUpdateRequest {
    
    // H (Frontend) tarafından 'güncellenebilen' alanlar:
    private String name;
    private double unitCost;
    private int alertThreshold;
    private int stockQuantity;
    private String imageUrl;
    // Dikkat et: 'id', 'stockQuantity' ve 'movements' burada YOK.
    // 'id' URL'den geliyor.
    // 'stockQuantity' ve 'movements' sadece 'sell'/'purchase' ile güncellenir.
}