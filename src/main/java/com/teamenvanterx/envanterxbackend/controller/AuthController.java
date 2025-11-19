package com.teamenvanterx.envanterxbackend.controller;

import com.teamenvanterx.envanterxbackend.model.Role;
import com.teamenvanterx.envanterxbackend.model.User;
import com.teamenvanterx.envanterxbackend.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin // Frontend'in (React) bağlanabilmesi için
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // POST /api/auth/register (Yeni Kullanıcı Kaydı)
    @PostMapping("/register")
    public User registerUser(@RequestBody User user) {
        // Şifreyi hash'le
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Rolü varsayılan olarak OPERATOR yap
        if(user.getRole() == null) {
            user.setRole(Role.OPERATOR);
        }

        return userRepository.save(user);
    }

    // GET /api/auth/me (Giriş yapan ben kimim?)
    @GetMapping("/me")
    public Principal getLoggedInUser(Principal principal) {
        return principal;
    }

    // --- YENİ EKLENEN KISIM: LOGOUT ---
    // POST /api/auth/logout
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
        // 1. Mevcut güvenlik bağlamını (kimlik bilgisini) al
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        // 2. Eğer kullanıcı giriş yapmışsa, Spring Security handler'ı ile çıkış yaptır
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }

        // 3. Başarılı mesajı dön
        return ResponseEntity.ok("Başarıyla çıkış yapıldı.");
    }
}