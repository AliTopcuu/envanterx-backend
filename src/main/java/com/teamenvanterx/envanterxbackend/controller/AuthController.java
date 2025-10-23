package com.teamenvanterx.envanterxbackend.controller;

import com.teamenvanterx.envanterxbackend.model.Role;
import com.teamenvanterx.envanterxbackend.model.User;
import com.teamenvanterx.envanterxbackend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal; // Giriş yapan kullanıcıyı almak için

@RestController
@RequestMapping("/api/auth")
@CrossOrigin // H'nin arayüzünün bağlanabilmesi için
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
        // ŞİFREYİ ŞİFRELE (HASH'LE)
        // Veritabanına şifreleri ASLA düz metin olarak kaydetmeyiz.
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Rolü varsayılan olarak OPERATOR yap (veya formdan gelen role'ü ayarla)
        if(user.getRole() == null) {
            user.setRole(Role.OPERATOR);
        }

        return userRepository.save(user);
    }

    // GET /api/auth/me (Giriş yapan ben kimim?)
    // H (Frontend), sayfa yenilendiğinde giriş yapmış kullanıcıyı 
    // doğrulamak için bu adresi kullanabilir.
    @GetMapping("/me")
    public Principal getLoggedInUser(Principal principal) {
        // Spring Security, httpBasic ile giriş yapıldığında
        // kullanıcıyı 'principal' nesnesine koyar.
        return principal;
    }
}