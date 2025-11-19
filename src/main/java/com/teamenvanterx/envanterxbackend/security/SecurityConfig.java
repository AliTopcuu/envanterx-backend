package com.teamenvanterx.envanterxbackend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration 
@EnableWebSecurity 
public class SecurityConfig {

    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 1. CSRF korumasını kapatıyoruz (REST API'ler için standarttır)
            .csrf(csrf -> csrf.disable())
            
            // 2. Session (Oturum) yönetimini kapatıyoruz.
            // API'miz "stateless" (durumsuz) olacak. Her istek kendini doğrulamalı.
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // 3. HTTP Basic (kullanıcı adı:şifre) ile giriş yapmayı basitçe açıyoruz
            .httpBasic(Customizer.withDefaults())

           
            .logout(logout -> logout.disable())
            
            // 4. ADRES (ENDPOINT) BAZLI YETKİLENDİRME (Plandaki Rollere Göre)
            .authorizeHttpRequests(auth -> auth
                
                // --- Plandaki 'Operatör' Yetkileri ---
                // Satış, Alım, Ürün Ekleme, Güncelleme
                .requestMatchers(HttpMethod.POST, "/api/stock/**").hasAnyRole("ADMIN", "OPERATOR")
                .requestMatchers(HttpMethod.POST, "/api/products").hasAnyRole("ADMIN", "OPERATOR")
                .requestMatchers(HttpMethod.PUT, "/api/products/**").hasAnyRole("ADMIN", "OPERATOR")

                // --- Plandaki 'Admin' Yetkileri ---
                // Ürün Silme (Sadece Admin yapabilsin)
                .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
                
                // --- Plandaki 'Ziyaretçi' Kısıtlaması (veya Giriş Yapan Herkes) ---
                // Ürün listeleme ve Raporları görmeyi herkes (giriş yapmış olan) yapabilsin
                .requestMatchers(HttpMethod.GET, "/api/products/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/reports/**").authenticated()

                // NOT: Şimdilik kullanıcı oluşturma adresini herkese açık bırakacağız
                .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()

                // Geri kalan tüm istekler mutlaka giriş (authentication) gerektirsin
                .anyRequest().authenticated()
            );

        return http.build();
    }
}