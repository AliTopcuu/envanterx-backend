package com.teamenvanterx.envanterxbackend.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


@RestController
@RequestMapping("/api/storage") // Yeni controller'ın temel adresi
public class StorageController {

    // Yükleme (Upload) Uç Noktası
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("image") MultipartFile file) {

        if (file.isEmpty()) {
            return new ResponseEntity<>("Dosya seçilmedi.", HttpStatus.BAD_REQUEST);
        }
        
        // *** GEÇİCİ MANTIK: SAHTE URL OLUŞTURMA ***
        // Gerçek projede bu kısımda dosya bulut depolamaya yüklenir (S3/Cloudinary)
        // ve gerçek URL alınır.
        
        String uniqueFileName = System.currentTimeMillis() + "-" + file.getOriginalFilename();
        // Bu adresi Railway'de bir CDN'e (Content Delivery Network) yüklediğinizi varsayıyoruz
        String accessUrl = "https://cdn.envanterx.com/images/" + uniqueFileName; 

        // Bu URL'yi Frontend'e geri gönderiyoruz
        return new ResponseEntity<>(accessUrl, HttpStatus.OK);
    }
}