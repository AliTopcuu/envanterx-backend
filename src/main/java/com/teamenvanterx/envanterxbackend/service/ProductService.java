package com.teamenvanterx.envanterxbackend.service;

import com.teamenvanterx.envanterxbackend.dto.ProductCreateRequest;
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

// 3. 'id' ve 'movements' alanları boş olan bu temiz nesneyi veritabanına kaydet
return productRepository.save(newProduct);
    }
    
    // Varolan bir ürünü güncelle
    public Product updateProduct(Integer productId, Product productDetails) {
        Product product = getProductById(productId); // Önce ürünü veritabanından bul
        
        // Sadece H'nin (Frontend) formdan göndereceği alanları güncelle
        product.setName(productDetails.getName());
        product.setUnitCost(productDetails.getUnitCost());
        product.setAlertThreshold(productDetails.getAlertThreshold());
        
        // ÖNEMLİ NOT: Stok miktarı (stockQuantity) buradan güncellenmemeli. 
        // Stok, sadece "satış" veya "alım" ile güncellenir.
        
        return productRepository.save(product); // Güncellenmiş ürünü kaydet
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