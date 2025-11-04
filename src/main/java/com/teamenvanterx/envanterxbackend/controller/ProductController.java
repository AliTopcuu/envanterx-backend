package com.teamenvanterx.envanterxbackend.controller;

import com.teamenvanterx.envanterxbackend.dto.ProductCreateRequest;
import com.teamenvanterx.envanterxbackend.dto.ProductUpdateRequest;
import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController // Bu sınıfın bir API Controller olduğunu belirtir
@RequestMapping("/api/products") // Bu Controller'daki tüm adreslerin başına /api/products gelsin
@CrossOrigin // H'nin Netlify'daki arayüzünün buraya bağlanabilmesi için şart!
public class ProductController {

    // İş mantığını içeren Service katmanımızı buraya enjekte ediyoruz
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET /api/products  (Tüm ürünleri getir)
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // GET /api/products/5  (ID'si 5 olan ürünü getir)
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Integer id) {
        Product product = productService.getProductById(id);
        return ResponseEntity.ok(product); // 200 OK cevabı ile ürünü döndür
    }

    // POST /api/products  (Yeni ürün yarat)
    @PostMapping
    public Product createProduct(@RequestBody ProductCreateRequest request) {
        // @RequestBody: H'nin yolladığı JSON'u Product nesnesine çevirir
        return productService.createProduct(request);
    }

    // PUT /api/products/5  (ID'si 5 olan ürünü güncelle)
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Integer id, @RequestBody ProductUpdateRequest request) {
        Product updatedProduct = productService.updateProduct(id, request);
        return ResponseEntity.ok(updatedProduct);
    }

    // DELETE /api/products/5  (ID'si 5 olan ürünü sil)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build(); // 204 No Content (Başarılı) cevabı döndür
    }
}