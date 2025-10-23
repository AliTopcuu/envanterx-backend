package com.teamenvanterx.envanterxbackend.security;

import com.teamenvanterx.envanterxbackend.model.User;
import com.teamenvanterx.envanterxbackend.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Spring Security, giriş (login) işlemi sırasında bu metodu çağırır
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Bizim Adım 6'da yazdığımız metodu kullanarak kullanıcıyı DB'den bul
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanıcı bulunamadı: " + username));

        // Kullanıcının rolünü Spring Security'nin anlayacağı formata çevir
        // Örn: "ADMIN" rolünü "ROLE_ADMIN" yetkisine dönüştür
        Collection<? extends GrantedAuthority> authorities = 
            Collections.singleton(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        // Spring'in kendi User nesnesini oluşturup döndür
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }
}