ppackage com.teamenvanterx.envanterxbackend.dto;

import lombok.Data;

@Data
public class StockRequest {
    private Integer productId;
    private int quantity;
    
    // YENİ EKLENEN ALAN:
    // Satışı yapan veya satın alan şirketin ID'si
    // (Eğer null gelirse anonim işlem sayılır)
    private Integer userId; 
}