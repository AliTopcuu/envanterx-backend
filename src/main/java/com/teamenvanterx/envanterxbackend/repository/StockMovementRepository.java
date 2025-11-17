package com.teamenvanterx.envanterxbackend.repository;

import com.teamenvanterx.envanterxbackend.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Integer> {
    
    // Bu metot, JPA tarafından otomatik olarak SQL sorgusuna çevrilir:
    // "createdAt tarihi verilen tarihten SONRA olanları bul ve YENİDEN ESKİYE sırala"
    List<StockMovement> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime date);
}