package com.spring_ai.chat.Memory.config;

import com.spring_ai.chat.Memory.entity.Role;
import com.spring_ai.chat.Memory.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    public void run(String... args) {
        if (!roleRepository.findByName("ROLE_USER").isPresent()) {
            Role role = new Role(1L ,"ROLE_USER");
            roleRepository.save(role);
        }
        if (!roleRepository.findByName("ROLE_ADMIN").isPresent()) {
            Role role = new Role(2L ,"ROLE_ADMIN");
            roleRepository.save(role);
        }
    }
}
