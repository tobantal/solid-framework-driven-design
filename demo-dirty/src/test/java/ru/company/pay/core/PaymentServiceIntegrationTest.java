package ru.company.pay.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PaymentServiceIntegrationTest {

    @Autowired
    private PaymentService paymentService;

    @TempDir
    static Path storageDir;

    @DynamicPropertySource
    static void storageProperties(DynamicPropertyRegistry registry) {
        registry.add("payments.storage-dir", () -> storageDir.toString());
    }

    @Test
    void saveThenFindRecentReturnsSavedPayment() {
        Payment saved = paymentService.save(100);

        assertNotNull(saved.id());
        assertNotNull(saved.createdAt());
        assertEquals(100, saved.amount());

        List<Payment> recent = paymentService.findRecent();
        assertTrue(recent.stream().anyMatch(payment -> payment.id().equals(saved.id())));
    }
}
