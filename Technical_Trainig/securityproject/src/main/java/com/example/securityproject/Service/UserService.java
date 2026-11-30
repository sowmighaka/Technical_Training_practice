package com.example.securityproject.Service;

import com.example.securityproject.Userrepo;
import com.example.securityproject.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    Userrepo userrepo;
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
    public String addUser(User user) {
        user.setPassword(encoder.encode(user.getPassword()));
        userrepo.save(user);
        return "User Added  Successfully";
    }
}
