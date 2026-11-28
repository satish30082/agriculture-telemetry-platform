package com.agritech.auth.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.agritech.auth.entity.Role;
import com.agritech.auth.entity.User;
import com.agritech.auth.repository.UserRepository;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    public CommandLineRunner seedUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                User demoFarmer = new User();
                demoFarmer.setFullName("Arjun Verma");
                demoFarmer.setEmail("farmer.demo@agritech.local");
                demoFarmer.setPassword(passwordEncoder.encode("Farmer@123"));
                demoFarmer.setPhone("+91-9876543210");
                demoFarmer.setFarmName("Green Valley Precision Farm");
                demoFarmer.setLocation("Nashik, Maharashtra");
                demoFarmer.setRole(Role.FARMER);
                demoFarmer.setVerified(true);

                User admin = new User();
                admin.setFullName("AgriTech Admin");
                admin.setEmail("admin@agritech.local");
                admin.setPassword(passwordEncoder.encode("Admin@123"));
                admin.setPhone("+91-9000000001");
                admin.setFarmName("AgriTech Command Center");
                admin.setLocation("Pune, Maharashtra");
                admin.setRole(Role.ADMIN);
                admin.setVerified(true);

                userRepository.save(demoFarmer);
                userRepository.save(admin);
                log.info("Seeded default verified demo farmer (farmer.demo@agritech.local) and admin user.");
            }
        };
    }
}
