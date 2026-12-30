package com.hcl.jwt.security;

import com.hcl.jwt.banking.AccountRepository;
import com.hcl.jwt.jwt.JwtPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Prevents Insecure Direct Object Reference (IDOR) by ensuring CUSTOMER principals
 * can only read or debit accounts owned by their own customerId.
 */
@Component("ownership")
public class AccountOwnershipGuard {

    private final AccountRepository accountRepository;

    public AccountOwnershipGuard(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public boolean canAccessAccount(String accountNumber, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        String callerCustomerId = extractCustomerId(authentication);
        if (callerCustomerId == null) {
            return false;
        }
        return accountRepository.findById(accountNumber)
                .map(acc -> acc.getCustomerId().equalsIgnoreCase(callerCustomerId))
                .orElse(false);
    }

    public boolean canAccessCustomer(String customerId, Authentication authentication) {
        if (isStaff(authentication)) {
            return true;
        }
        String callerCustomerId = extractCustomerId(authentication);
        return callerCustomerId != null && callerCustomerId.equalsIgnoreCase(customerId);
    }

    private boolean isStaff(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TELLER") || a.getAuthority().equals("ROLE_ADMIN"));
    }

    private String extractCustomerId(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof JwtPrincipal principal) {
            return principal.customerId();
        }
        return null;
    }
}
