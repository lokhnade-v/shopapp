package com.yash.shopapp.config;

import com.yash.shopapp.models.Role;
import com.yash.shopapp.models.User;
import com.yash.shopapp.repository.RoleRepository;
import com.yash.shopapp.repository.UserRepository;
import com.yash.shopapp.enums.RoleName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Component to initialize sample data in the database.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initializeRoles();
        initializeUsers();
        logger.info("Database initialization completed successfully");
    }

    private void initializeRoles() {
        if (roleRepository.count() == 0) {
            Role userRole = new Role();
            userRole.setName(RoleName.ROLE_USER);

            Role adminRole = new Role();
            adminRole.setName(RoleName.ROLE_ADMIN);

            roleRepository.saveAll(Arrays.asList(userRole, adminRole));
            logger.info("Default roles created: ROLE_USER, ROLE_ADMIN");
        }
    }

    private void initializeUsers() {
        if (userRepository.count() == 0) {
            // Create admin user
            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setEmail("admin@shopapp.com");
            admin.setPassword(passwordEncoder.encode("admin123"));

            Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Admin role not found"));
            admin.setRoles(Arrays.asList(adminRole));

            // Create regular user
            User user = new User();
            user.setFirstName("John");
            user.setLastName("Doe");
            user.setEmail("john.doe@example.com");
            user.setPassword(passwordEncoder.encode("password123"));

            Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                    .orElseThrow(() -> new RuntimeException("User role not found"));
            user.setRoles(Arrays.asList(userRole));

            userRepository.saveAll(Arrays.asList(admin, user));
            logger.info("Sample users created: admin@shopapp.com, john.doe@example.com");
        }
    }
}