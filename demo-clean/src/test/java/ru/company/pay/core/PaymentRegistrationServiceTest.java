package ru.company.pay.core;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentRegistrationServiceTest {

    private static final UUID PAYMENT_ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 12, 10, 30, 0);

    @Test
    void saveAssignsIdAndTimestampAndStoresPayment() {
        InMemoryPaymentRepository repository = new InMemoryPaymentRepository();
        PaymentRegistrationServiceImpl service = new PaymentRegistrationServiceImpl(
                repository, () -> NOW, () -> PAYMENT_ID,
                type -> NoOpAppLogger.INSTANCE);

        Payment saved = service.save(100);

        assertEquals(PAYMENT_ID, saved.id());
        assertEquals(NOW, saved.createdAt());
        assertEquals(100, saved.amount());
        assertEquals(1, repository.findAll().size());
        assertEquals(PAYMENT_ID, repository.findAll().get(0).id());
    }
}
