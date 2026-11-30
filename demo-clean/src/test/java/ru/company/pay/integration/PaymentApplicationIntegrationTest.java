package ru.company.pay.integration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import ru.company.pay.core.Payment;
import ru.company.pay.core.PaymentQueryService;
import ru.company.pay.core.PaymentRegistrationService;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class PaymentApplicationIntegrationTest {

    @Autowired
    private PaymentRegistrationService registrationService;

    @Autowired
    private PaymentQueryService queryService;

    @TempDir
    static Path storageDir;

    @DynamicPropertySource
    static void storageProperties(DynamicPropertyRegistry registry) {
        registry.add("payments.storage-dir", () -> storageDir.toString());
    }

    @Test
    void compositionRootWiresCoreWithAdapters() {
        Payment saved = registrationService.save(100);

        assertNotNull(saved.id());
        assertNotNull(saved.createdAt());

        List<Payment> recent = queryService.findRecent();
        assertTrue(recent.stream().anyMatch(payment -> payment.id().equals(saved.id())));
    }
}
