package com.teamenvanterx.envanterxbackend.dto;

import lombok.Data;

@Data // Lombok: get/set metotlarını otomatik oluşturur
public class StockRequest {
    // H'nin yollayacağı JSON bu 2 alanı içerecek:
    private Integer productId;
    private int quantity;
    private String counterparty;
    private String note;
}