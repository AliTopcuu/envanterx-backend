package com.teamenvanterx.envanterxbackend.repository;

import com.teamenvanterx.envanterxbackend.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, Integer> {
    // Stok hareketleri için temel CRUD işlemleri (save, findAll vb.)
    // şimdilik yeterli. Spring Data JPA bunları otomatik sağlar.
}