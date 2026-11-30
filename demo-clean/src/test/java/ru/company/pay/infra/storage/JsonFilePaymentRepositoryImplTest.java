package ru.company.pay.infra.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.company.pay.core.Payment;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonFilePaymentRepositoryImplTest {

    @TempDir
    Path storageDir;

    @Test
    void saveThenFindAllRoundTripsPaymentThroughFile() {
        JsonFilePaymentRepositoryImpl repository = new JsonFilePaymentRepositoryImpl(storageDir);
        Payment payment = new Payment(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                100, LocalDateTime.of(2026, 11, 12, 10, 30, 0));

        repository.save(payment);
        List<Payment> all = repository.findAll();

        assertEquals(1, all.size());
        assertEquals(payment, all.get(0));
    }

    @Test
    void findAllReturnsEmptyWhenFileMissing() {
        JsonFilePaymentRepositoryImpl repository = new JsonFilePaymentRepositoryImpl(storageDir);

        assertTrue(repository.findAll().isEmpty());
    }
}
