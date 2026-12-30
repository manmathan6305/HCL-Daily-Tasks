package com.hcl.security.auth;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserSeedConfig {

    @Bean
    CommandLineRunner seedUsers(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            seedIfMissing(userRepository, passwordEncoder, "reader", "Reader@123", Role.USER, null);
            seedIfMissing(userRepository, passwordEncoder, "librarian", "Admin@123", Role.ADMIN, null);
            seedIfMissing(userRepository, passwordEncoder, "ananya.rao", "Cust@123", Role.CUSTOMER, "CUST001");
            seedIfMissing(userRepository, passwordEncoder, "teller.kiran", "Teller@123", Role.TELLER, null);
            seedIfMissing(userRepository, passwordEncoder, "bank.admin", "BankAdmin@123", Role.ADMIN, null);
        };
    }

    private void seedIfMissing(
            AppUserRepository repo, PasswordEncoder encoder,
            String username, String rawPassword, Role role, String customerId) {
        if (!repo.existsByUsernameIgnoreCase(username)) {
            repo.save(new AppUserEntity(username, encoder.encode(rawPassword), role, customerId, true));
        }
    }
}
