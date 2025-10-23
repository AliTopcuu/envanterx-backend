package com.teamenvanterx.envanterxbackend.repository;

import com.teamenvanterx.envanterxbackend.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; 
import java.util.List; 

// JpaRepository<Hangi Tabloyu yönetiyor?, O tablonun ID'sinin (Primary Key) tipi ne?>
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Spring Data JPA, bizim için findAll(), findById(), save(), deleteById()
    // gibi tüm temel CRUD (Ekle, Bul, Sil, Güncelle) metotlarını
    // BU SATIR SAYESİNDE otomatik olarak hazırlar.
    
    // --- Raporlama Görevleri (H'nin paneli için) ---

    // Eşik seviyesinin altında olan ürünleri bulan özel sorgu
    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= p.alertThreshold")
    List<Product> findLowStockProducts();

    // Toplam stok değerini hesaplayan sorgu
    @Query("SELECT SUM(p.stockQuantity * p.unitCost) FROM Product p")
    Double getTotalStockValue();
}