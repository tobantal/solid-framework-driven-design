package ru.company.pay.infra.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.company.pay.core.Payment;
import ru.company.pay.core.PaymentReadRepository;
import ru.company.pay.core.PaymentWriteRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Адаптер хранилища журнала: JSON-файл (Jackson и Files - внутренности
 * реализации). Синхронизация компенсирует отсутствие транзакций
 * у файлового хранилища: согласованность обеспечивает адаптер,
 * там же, где технология. Блокировка общая для всех экземпляров:
 * бины портов чтения и записи создают разные экземпляры адаптера
 * над одним файлом.
 */
public class JsonFilePaymentRepositoryImpl implements PaymentReadRepository, PaymentWriteRepository {

    /** Общий монитор файлового доступа. */
    private static final Object FILE_LOCK = new Object();

    private final ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final Path file;

    public JsonFilePaymentRepositoryImpl(Path storageDir) {
        this.file = storageDir.resolve("payments.json");
    }

    @Override
    public List<Payment> findAll() {
        synchronized (FILE_LOCK) {
            try {
                if (!Files.exists(file)) {
                    return new ArrayList<>();
                }
                return objectMapper.readValue(Files.readString(file), new TypeReference<List<Payment>>() {
                });
            } catch (IOException e) {
                throw new UncheckedIOException("Failed to read payments file: " + file, e);
            }
        }
    }

    @Override
    public Payment save(Payment payment) {
        synchronized (FILE_LOCK) {
            try {
                List<Payment> payments = findAll();
                payments.add(payment);
                Files.createDirectories(file.getParent());
                Files.writeString(file, objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(payments));
                return payment;
            } catch (IOException e) {
                throw new UncheckedIOException("Failed to write payments file: " + file, e);
            }
        }
    }
}
