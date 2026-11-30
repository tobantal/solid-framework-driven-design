package ru.company.pay.core;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentQueryServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 12, 10, 30, 0);

    @Test
    void findRecentReturnsOnlyPaymentsWithinRecentDays() {
        InMemoryPaymentRepository repository = new InMemoryPaymentRepository();
        repository.save(new Payment(UUID.fromString("22222222-2222-2222-2222-222222222222"),
                100, NOW.minusDays(3)));
        repository.save(new Payment(UUID.fromString("33333333-3333-3333-3333-333333333333"),
                200, NOW.minusDays(30)));
        PaymentQueryServiceImpl service = new PaymentQueryServiceImpl(
                repository, () -> NOW, new PaymentSettingsImpl(7),
                type -> NoOpAppLogger.INSTANCE);

        List<Payment> recent = service.findRecent();

        assertEquals(1, recent.size());
        assertEquals(100, recent.get(0).amount());
    }
}
