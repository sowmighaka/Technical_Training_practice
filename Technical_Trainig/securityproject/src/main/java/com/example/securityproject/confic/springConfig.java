package com.example.securityproject.confic;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class springConfig {
    @Autowired
    UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(customizer -> customizer.disable())
                .authorizeHttpRequests(request -> request
                        .requestMatchers("/adduser").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(Customizer.withDefaults())
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

//    @Bean
//    public SecurityFilterChain  securityFilterChain(HttpSecurity http) {
//
//        http.csrf(customizer->customizer.disable())
//        .authorizeHttpRequests(request->request.anyRequest().authenticated())
//        .formLogin(Customizer.withDefaults())
//        .httpBasic(Customizer.withDefaults());
//        return http.build();
//
//    }

//    @Bean
//    public UserDetailsService  userDetailsService() {
//        UserDetails user1= User
//                .withDefaultPasswordEncoder()
//                .username("user1")
//                .password("1234")
//                .roles("user")
//                .build();
//
//        UserDetails user2=User
//                .withDefaultPasswordEncoder()
//                .username("user2")
//                .password("4321")
//                .roles("user")
//                .build();
//        UserDetails user3=User
//                .withDefaultPasswordEncoder()
//                .username("user3")
//                .password("0987")
//                .roles("user")
//                .build();
//        return new InMemoryUserDetailsManager(user1,user2,user3);
//    }

    @Bean
    public AuthenticationProvider authenticationManagerBean() throws Exception {
        DaoAuthenticationProvider provider=new DaoAuthenticationProvider(userDetailsService);
       provider.setPasswordEncoder(new BCryptPasswordEncoder(12));
//provider.setPasswordEncoder(NoOpPasswordEncoder.getInstance());
        return provider;
    }
}
