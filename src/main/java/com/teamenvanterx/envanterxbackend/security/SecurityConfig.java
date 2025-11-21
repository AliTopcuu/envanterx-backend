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
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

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
            // 0. CORS Ayarlarını Aktif Ediyoruz (En üste ekledik)
            .cors(Customizer.withDefaults())

            // 1. CSRF korumasını kapatıyoruz
            .csrf(csrf -> csrf.disable())
            
            // 2. Session (Oturum) yönetimini kapatıyoruz.
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // 3. HTTP Basic ile giriş
            .httpBasic(Customizer.withDefaults())

            .logout(logout -> logout.disable())
            
            // 4. ADRES (ENDPOINT) BAZLI YETKİLENDİRME
            .authorizeHttpRequests(auth -> auth
                // --- Operatör Yetkileri ---
                .requestMatchers(HttpMethod.POST, "/api/stock/**").hasAnyRole("ADMIN", "OPERATOR")
                .requestMatchers(HttpMethod.POST, "/api/products").hasAnyRole("ADMIN", "OPERATOR")
                .requestMatchers(HttpMethod.PUT, "/api/products/**").hasAnyRole("ADMIN", "OPERATOR")

                // --- Admin Yetkileri ---
                .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
                
                // --- Ziyaretçi / Okuma Yetkileri ---
                .requestMatchers(HttpMethod.GET, "/api/products/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/reports/**").authenticated()

                // --- Herkese Açık ---
                .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()

                // Geri kalanlar
                .anyRequest().authenticated()
            );

        return http.build();
    }

    /**
     * CORS Konfigürasyonu
     * Belirtilen IP adresinden gelen isteklere izin verir.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // İzin verilen kaynaklar (Buraya istediğin IP'yi ekledik)
        // Tarayıcılar genelde sondaki '/' işaretini siler, garanti olsun diye ikisini de ekledim.
        configuration.setAllowedOrigins(Arrays.asList(
            "http://35.205.246.217", 
            "http://35.205.246.217/"
        ));
        
        // İzin verilen HTTP Metotları
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        
        // İzin verilen Başlıklar (Authorization, Content-Type vb.)
        configuration.setAllowedHeaders(List.of("*"));
        
        // Kimlik bilgisi (Credentials) gönderimine izin ver (Gerekirse true yapabilirsiniz)
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}