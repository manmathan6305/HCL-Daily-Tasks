package com.hcl.jwt.auth;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserSeedConfig {

    @Bean
    CommandLineRunner seedJwtUsers(AppUserRepository repo, PasswordEncoder encoder) {
        return args -> {
            seed(repo, encoder, "ananya.rao", "Cust@123", Role.CUSTOMER, "CUST001");
            seed(repo, encoder, "rohit.mehta", "Cust@456", Role.CUSTOMER, "CUST002");
            seed(repo, encoder, "teller.kiran", "Teller@123", Role.TELLER, null);
            seed(repo, encoder, "bank.admin", "BankAdmin@123", Role.ADMIN, null);
        };
    }

    private void seed(
            AppUserRepository repo, PasswordEncoder encoder,
            String username, String rawPassword, Role role, String customerId) {
        if (!repo.existsByUsernameIgnoreCase(username)) {
            repo.save(new AppUserEntity(username, encoder.encode(rawPassword), role, customerId, true));
        }
    }
}
