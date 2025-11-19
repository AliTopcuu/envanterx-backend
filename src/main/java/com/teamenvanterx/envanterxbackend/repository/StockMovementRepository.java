package com.teamenvanterx.envanterxbackend.repository;

import com.teamenvanterx.envanterxbackend.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Integer> {
    
    // MEVCUT: Tarih filtresi (Bunu muhtemelen raporlar veya dashboard için kullanıyordun)
    List<StockMovement> findByCreatedAtAfterOrderByCreatedAtDesc(LocalDateTime date);

    

    // 1. ADMIN İÇİN: Tüm kayıtları getir ama en yeniden en eskiye sırala
    List<StockMovement> findAllByOrderByCreatedAtDesc();

    // 2. USER/OPERATOR İÇİN: Sadece "createdBy" alanı şu isim olanları getir
    List<StockMovement> findByCreatedByOrderByCreatedAtDesc(String username);
}