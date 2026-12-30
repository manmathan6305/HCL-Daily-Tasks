package com.hcl.jwt.banking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class BankingController {

    public record AccountDto(String accountNumber, String customerId, String branchCode, String accountType, BigDecimal balance, String status) {}
    public record TransferRequest(@NotBlank String sourceAccount, @NotBlank String destinationAccount, @NotNull @DecimalMin("1.00") BigDecimal amount) {}

    private final AccountRepository accountRepository;

    public BankingController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @PreAuthorize("hasAnyRole('TELLER', 'ADMIN')")
    @GetMapping("/accounts")
    public ResponseEntity<List<AccountDto>> listAllAccounts() {
        return ResponseEntity.ok(accountRepository.findAll().stream().map(this::toDto).toList());
    }

    @PreAuthorize("@ownership.canAccessAccount(#accountNumber, authentication)")
    @GetMapping("/accounts/{accountNumber}")
    public ResponseEntity<AccountDto> getAccount(@PathVariable String accountNumber) {
        AccountEntity acc = accountRepository.findById(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        return ResponseEntity.ok(toDto(acc));
    }

    @PreAuthorize("@ownership.canAccessCustomer(#customerId, authentication)")
    @GetMapping("/customers/{customerId}/accounts")
    public ResponseEntity<List<AccountDto>> customerAccounts(@PathVariable String customerId) {
        return ResponseEntity.ok(accountRepository.findByCustomerIdIgnoreCase(customerId).stream().map(this::toDto).toList());
    }

    @Transactional
    @PreAuthorize("@ownership.canAccessAccount(#req.sourceAccount(), authentication)")
    @PostMapping("/transfers")
    public ResponseEntity<Map<String, Object>> transfer(@Valid @RequestBody TransferRequest req) {
        AccountEntity src = accountRepository.findById(req.sourceAccount())
                .orElseThrow(() -> new IllegalArgumentException("Source not found"));
        AccountEntity dest = accountRepository.findById(req.destinationAccount())
                .orElseThrow(() -> new IllegalArgumentException("Destination not found"));
        if (src.getBalance().compareTo(req.amount()) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        src.setBalance(src.getBalance().subtract(req.amount()));
        dest.setBalance(dest.getBalance().add(req.amount()));
        accountRepository.save(src);
        accountRepository.save(dest);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "sourceBalance", src.getBalance(),
                "destinationBalance", dest.getBalance()));
    }

    private AccountDto toDto(AccountEntity a) {
        return new AccountDto(a.getAccountNumber(), a.getCustomerId(), a.getBranchCode(), a.getAccountType(), a.getBalance(), a.getStatus());
    }
}
