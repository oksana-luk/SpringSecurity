package com.example.demo.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStorage extends JpaRepository<User, Long> {

    public User findByEmail(String email);    
}
