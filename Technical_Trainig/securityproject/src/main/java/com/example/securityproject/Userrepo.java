package com.example.securityproject;

import com.example.securityproject.model.User;
import org.springframework.data.jpa.repository.JpaRepository;


public interface Userrepo extends JpaRepository<User, String> {
    User findByname(String username);
}
