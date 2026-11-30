package ru.company.pay.core;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class PaymentService {

    /** Общий монитор файлового доступа. */
    private static final Object FILE_LOCK = new Object();

    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Value("${payments.recent-days:7}")
    private int recentDays;

    @Value("${payments.storage-dir:data}")
    private String storageDir;

    public Payment save(long amount) {
        log.info("Saving payment, amount = {}", amount);
        Payment payment = new Payment(UUID.randomUUID(), amount, LocalDateTime.now());
        synchronized (FILE_LOCK) {
            List<Payment> payments = readAll();
            payments.add(payment);
            writeAll(payments);
            log.info("Payment {} saved, total in file: {}", payment.id(), payments.size());
        }
        return payment;
    }

    public List<Payment> findRecent() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(recentDays);
        List<Payment> recent;
        synchronized (FILE_LOCK) {
            recent = readAll().stream()
                    .filter(payment -> payment.createdAt().isAfter(threshold))
                    .toList();
        }
        log.info("Found {} recent payments for last {} days", recent.size(), recentDays);
        return recent;
    }

    private List<Payment> readAll() {
        Path file = storageFile();
        try {
            if (!Files.exists(file)) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(Files.readString(file), new TypeReference<List<Payment>>() {
            });
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read payments file: " + file, e);
        }
    }

    private void writeAll(List<Payment> payments) {
        Path file = storageFile();
        try {
            Files.createDirectories(Path.of(storageDir));
            Files.writeString(file, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(payments));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write payments file: " + file, e);
        }
    }

    private Path storageFile() {
        return Path.of(storageDir, "payments.json");
    }
}
