package com.example.securityproject.Service;

import com.example.securityproject.Userrepo;
import com.example.securityproject.model.User;
import com.example.securityproject.model.UserPrinciple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserDetailService implements UserDetailsService {
    @Autowired
    Userrepo repo;
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
      User user=repo.findByname(username);
      if(user==null){
          throw new UsernameNotFoundException(username);
      }else{
          return new UserPrinciple(user);
      }
    }
}
