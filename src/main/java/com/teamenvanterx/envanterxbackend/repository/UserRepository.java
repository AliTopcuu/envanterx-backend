package com.teamenvanterx.envanterxbackend.repository;

import com.teamenvanterx.envanterxbackend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional; // Bu satır önemli

public interface UserRepository extends JpaRepository<User, Integer> {
    
    // Spring Security (giriş işlemi) için kullanıcıyı "username" ile
    // bulmamıza yarayacak özel bir metot tanımı:
    Optional<User> findByUsername(String username);
}