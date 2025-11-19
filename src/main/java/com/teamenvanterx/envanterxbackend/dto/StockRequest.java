package com.teamenvanterx.envanterxbackend.dto;

import lombok.Data;

@Data
public class StockRequest {
    
    private Integer productId;
    private int quantity;
    
    // Satışı yapan veya satın alan şirketin ID'si
    private Integer userId; 
}