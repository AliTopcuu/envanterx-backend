package com.teamenvanterx.envanterxbackend.controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/storage")
@CrossOrigin // Frontend erişimi için
public class StorageController {

    // application.properties'den bilgileri çekiyoruz
    @Value("${cloudinary.cloud-name}")
    private String cloudName;

    @Value("${cloudinary.api-key}")
    private String apiKey;

    @Value("${cloudinary.api-secret}")
    private String apiSecret;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("image") MultipartFile file) {

        if (file.isEmpty()) {
            return new ResponseEntity<>("Dosya seçilmedi.", HttpStatus.BAD_REQUEST);
        }

        try {
            // 1. Cloudinary Bağlantısını Kur
            Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
            ));

            // 2. Dosyayı Cloudinary'ye Yükle
            // 'file.getBytes()' dosyanın içeriğini alır
            Map<String, Object> uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.emptyMap());

            // 3. Yüklenen Resmin Gerçek URL'sini Al
            String realImageUrl = (String) uploadResult.get("url");
            // Daha güvenli HTTPS linki isterseniz: (String) uploadResult.get("secure_url");

            System.out.println("Resim yüklendi: " + realImageUrl);

            // 4. URL'yi Frontend'e Dön
            return new ResponseEntity<>(realImageUrl, HttpStatus.OK);

        } catch (IOException e) {
            e.printStackTrace();
            return new ResponseEntity<>("Resim yüklenirken hata oluştu: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}