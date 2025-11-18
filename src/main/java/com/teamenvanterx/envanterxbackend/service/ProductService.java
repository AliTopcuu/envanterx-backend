package com.teamenvanterx.envanterxbackend.service;

import com.teamenvanterx.envanterxbackend.dto.ProductCreateRequest;
import com.teamenvanterx.envanterxbackend.dto.ProductUpdateRequest;
// Gerekli kütüphaneleri import ediyoruz
import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.model.StockMovement;
import com.teamenvanterx.envanterxbackend.repository.ProductRepository;
import com.teamenvanterx.envanterxbackend.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Bu çok önemli!
import java.util.List;

@Service // Bu sınıfın bir "Service" katmanı olduğunu Spring'e bildirir
public class ProductService {

    // Veritabanı ile konuşacak Repository'leri buraya "enjekte" ediyoruz
    // 'final' olarak işaretliyoruz ki değiştirilemesinler
    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    // Constructor Injection: Spring bu servisi oluştururken
    // otomatik olarak repository'leri bulup bize verecek.
    public ProductService(ProductRepository productRepository, StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    // --- TEMEL CRUD İŞLEMLERİ (API bunları kullanacak) ---

    // Tüm ürünleri getir
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Tek bir ürünü ID ile getir
    public Product getProductById(Integer productId) {
        // findById bir "Optional" döner, .orElseThrow ile ürün yoksa hata fırlatırız.
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Ürün bulunamadı: " + productId));
    }

    // Yeni bir ürün oluştur
    public Product createProduct(ProductCreateRequest request) {
        Product newProduct = new Product();

// 2. Bu yeni nesneyi, H'nin (Frontend) yolladığı DTO'daki verilerle doldur
newProduct.setName(request.getName());
newProduct.setStockQuantity(request.getStockQuantity());
newProduct.setUnitCost(request.getUnitCost());
newProduct.setAlertThreshold(request.getAlertThreshold());
newProduct.setImageUrl(request.getImageUrl());
newProduct.setCategory(request.getCategory());
// 3. 'id' ve 'movements' alanları boş olan bu temiz nesneyi veritabanına kaydet
return productRepository.save(newProduct);
    }
    
    // Varolan bir ürünü güncelle
    @Transactional
    public Product updateProduct(Integer productId, ProductUpdateRequest request) {
        // 1. Önce ürünü veritabanından bul
Product product = getProductById(productId);

    // 2. Diğer alanları (isim, maliyet, eşik) DTO'dan güncelle
    product.setName(request.getName());
    product.setUnitCost(request.getUnitCost());
    product.setAlertThreshold(request.getAlertThreshold());
    product.setImageUrl(request.getImageUrl());
    product.setCategory(request.getCategory());
    // 3. STOK KONTROLÜ VE HAREKET KAYDI (Yeni mantık)
    // İstenen yeni stok miktarı (request'ten gelen) ile 
    // veritabanındaki eski stok miktarı birbirinden FARKLI MI?
    if (product.getStockQuantity() != request.getStockQuantity()) {

        // Farklıysa, aradaki farkı hesapla
        int fark = request.getStockQuantity() - product.getStockQuantity(); 
        // Örn: Yeni=50, Eski=40 -> Fark = +10 (Stok Düzeltme Girişi)
        // Örn: Yeni=30, Eski=40 -> Fark = -10 (Stok Düzeltme Çıkışı / Kayıp)

        // Bu farkı kaydetmek için yeni bir Stok Hareketi oluştur
        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setQuantity(fark); // Aradaki farkı kaydet (pozitif veya negatif)
        movement.setType("MANUEL_DUZELTME"); // Tipini 'DÜZELTME' yap

        // Yeni hareketi veritabanına kaydet
        stockMovementRepository.save(movement);

        // 4. Şimdi ürünün stok miktarını istenen yeni miktara ayarla
        product.setStockQuantity(request.getStockQuantity());
    }

    // 5. Ürünün son halini (güncellenmiş isim VE stokla) kaydet
    // (@Transactional sayesinde bu iki 'save' işlemi de başarılı olursa onaylanır)
    return productRepository.save(product);
    }
    
    // Bir ürünü sil
    public void deleteProduct(Integer productId) {
        // Önce ürünü bulmamız gerekmez, JpaRepository bunu halleder.
        productRepository.deleteById(productId);
    }

    // --- STOK GÜNCELLEME ALGORİTMASI (Projenin Kalbi) ---

    // @Transactional: Bu anotasyon bir sigortadır.
    // Bu metot bir "bütün"dür. 
    // Eğer metot içinde (örn: 3. adımda stok hareketi kaydederken) bir hata olursa, 
    // yaptığı ilk işlemi (2. adımdaki stok düşürmeyi) OTOMATİK olarak geri alır. 
    // Böylece veritabanında tutarsız veri (stoğu düşmüş ama hareketi olmayan) kalmaz.
    
    @Transactional
    public Product sellProduct(Integer productId, int quantityToSell) {
        // 1. Ürünü veritabanından bul
        Product product = getProductById(productId);

        // 2. İş Kuralı: Stok kontrolü
        if (product.getStockQuantity() < quantityToSell) {
            // Eğer stok yetersizse, hata fırlat. @Transactional sayesinde işlem iptal edilir.
            throw new RuntimeException("Yetersiz stok! Mevcut stok: " + product.getStockQuantity());
        }

        // 3. Stok Güncelleme
        product.setStockQuantity(product.getStockQuantity() - quantityToSell);
        Product updatedProduct = productRepository.save(product); // Stok düşürülmüş halini kaydet

        // 4. Stok Hareketini Kaydetme (Audit Log)
        StockMovement movement = new StockMovement();
        movement.setProduct(updatedProduct);
        movement.setQuantity(-quantityToSell); // Satış olduğu için NEGATİF
        movement.setType("SATIS");
        stockMovementRepository.save(movement); // Hareketi kaydet

        return updatedProduct; // H'ye (Frontend) güncel ürünü ve stok durumunu yolla
    }
    
    @Transactional
    public Product purchaseProduct(Integer productId, int quantityToPurchase) {
        // 1. Ürünü bul
        Product product = getProductById(productId);
        
        // 2. Stoğu artır (alım yapıldığı için kontrol gerekmez)
        product.setStockQuantity(product.getStockQuantity() + quantityToPurchase);
        Product updatedProduct = productRepository.save(product);

        // 3. Hareketi kaydet
        StockMovement movement = new StockMovement();
        movement.setProduct(updatedProduct);
        movement.setQuantity(quantityToPurchase); // Alım olduğu için POZİTİF
        movement.setType("SATIN_ALMA");
        stockMovementRepository.save(movement);

        return updatedProduct;
    }
    
    // --- Raporlama Servisleri (H'nin Dashboard'u için) ---
    
    // Eşik altı ürünleri getir
    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }
    
    // Toplam stok değerini (tüm ürünlerin maliyet * stok) hesapla
    public double getTotalStockValue() {
        Double totalValue = productRepository.getTotalStockValue();
        // Eğer veritabanı boşsa (hiç ürün yoksa) SUM sorgusu null dönebilir.
        // Bunu engellemek için kontrol yapıyoruz.
        return (totalValue != null) ? totalValue : 0.0;
    }
}