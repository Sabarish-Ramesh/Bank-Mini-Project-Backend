package com.rsdrawz.bankapplication.service;

import com.rsdrawz.bankapplication.dto.CreateAccountRequest;
import com.rsdrawz.bankapplication.entity.Account;
import com.rsdrawz.bankapplication.entity.Customer;
import com.rsdrawz.bankapplication.exception.InsufficientFundsException;
import com.rsdrawz.bankapplication.exception.ResourceNotFoundException;
import com.rsdrawz.bankapplication.repository.AccountRepository;
import com.rsdrawz.bankapplication.repository.CustomerRepository;
import com.rsdrawz.bankapplication.testsupport.SecurityTestUtils;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock(lenient = true)
    AccountRepository accountRepo;
    @Mock(lenient = true)
    CustomerRepository customerRepo;
    @Mock
    TransactionService transactionService;

    @InjectMocks
    AccountService service;

    Customer current;
    Customer other;

    @BeforeEach
    void setup() {
        current = Customer.builder()
                .id(10L).email("user@bank.com").name("User")
                .role("ROLE_CUSTOMER").build();

        other = Customer.builder()
                .id(20L).email("other@bank.com").name("Other")
                .role("ROLE_CUSTOMER").build();

        when(customerRepo.findByEmail("user@bank.com")).thenReturn(java.util.Optional.of(current));
        SecurityTestUtils.setAuth("user@bank.com", "ROLE_CUSTOMER");
    }

    @AfterEach
    void teardown() {
        SecurityTestUtils.clearAuth();
    }

    @Test
    void createForCurrentUser_ok_recordsOpeningDeposit() {
        var req = new CreateAccountRequest(100.0, "SAVINGS");
        var saved = Account.builder()
                .id(1L).accountNo("ACC123").balance(100.0).accountType("SAVINGS").customer(current).build();
        when(accountRepo.save(any(Account.class))).thenReturn(saved);

        var dto = service.createForCurrentUser(req);

        assertThat(dto.getAccountNo()).isEqualTo("ACC123");
        assertThat(dto.getBalance()).isEqualTo(100.0);
        verify(transactionService).record(eq(saved), eq("Deposit"), eq(100.0), eq(current.getId()));
    }

    @Test
    void createForCurrentUser_badInitialBalance_throws() {
        var req = new CreateAccountRequest(0.0, "SAVINGS");
        assertThatThrownBy(() -> service.createForCurrentUser(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Initial balance must be greater than 0");
    }

    @Test
    void depositToSelf_ok() {
        var acc = Account.builder().id(1L).accountNo("ACC-A").balance(100.0).customer(current).build();
        when(accountRepo.findByAccountNo("ACC-A")).thenReturn(java.util.Optional.of(acc));

        var updated = service.depositToSelf("ACC-A", 50.0);

        assertThat(updated.getBalance()).isEqualTo(150.0);
        verify(transactionService).record(eq(acc), eq("Deposit"), eq(50.0), eq(current.getId()));
    }

    @Test
    void depositToSelf_notOwner_throws() {
        var acc = Account.builder().id(1L).accountNo("ACC-B").balance(100.0).customer(other).build();
        when(accountRepo.findByAccountNo("ACC-B")).thenReturn(java.util.Optional.of(acc));

        assertThatThrownBy(() -> service.depositToSelf("ACC-B", 10.0))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class)
                .hasMessageContaining("You cannot access this account");
    }

    @Test
    void withdraw_ok() {
        var acc = Account.builder().id(1L).accountNo("ACC-A").balance(100.0).customer(current).build();
        when(accountRepo.findByAccountNo("ACC-A")).thenReturn(java.util.Optional.of(acc));

        var updated = service.withdraw("ACC-A", 40.0);

        assertThat(updated.getBalance()).isEqualTo(60.0);
        verify(transactionService).record(eq(acc), eq("Withdrawal"), eq(40.0), eq(current.getId()));
    }

    @Test
    void withdraw_insufficientFunds_throws() {
        var acc = Account.builder().id(1L).accountNo("ACC-A").balance(30.0).customer(current).build();
        when(accountRepo.findByAccountNo("ACC-A")).thenReturn(java.util.Optional.of(acc));

        assertThatThrownBy(() -> service.withdraw("ACC-A", 50.0))
                .isInstanceOf(InsufficientFundsException.class)
                .hasMessageContaining("Insufficient balance");
    }

    @Test
    void transfer_ok() {
        var from = Account.builder().id(1L).accountNo("ACC-F").balance(200.0).customer(current).build();
        var to = Account.builder().id(2L).accountNo("ACC-T").balance(50.0).customer(other).build();

        when(accountRepo.findByAccountNo("ACC-F")).thenReturn(java.util.Optional.of(from));
        when(accountRepo.findByAccountNo("ACC-T")).thenReturn(java.util.Optional.of(to));

        service.transfer("ACC-F", "ACC-T", 75.0);

        assertThat(from.getBalance()).isEqualTo(125.0);
        assertThat(to.getBalance()).isEqualTo(125.0);

        verify(transactionService).record(eq(from), eq("Transfer-Out"), eq(75.0), eq(current.getId()));
        verify(transactionService).record(eq(to), eq("Transfer-In"), eq(75.0), eq(other.getId()));
    }

    @Test
    void transfer_sameAccount_throws() {
        assertThatThrownBy(() -> service.transfer("ACC-X", "ACC-X", 10.0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cannot transfer to the same account");
    }

    @Test
    void getByAccountNoEnforced_notFound_throws() {
        when(accountRepo.findByAccountNo("ACC-Z")).thenReturn(java.util.Optional.empty());
        assertThatThrownBy(() -> service.getByAccountNoEnforced("ACC-Z"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
