package ru.company.pay.infra.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.company.pay.core.Payment;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Проверяет согласованность двух экземпляров адаптера над одним файлом:
 * бины портов чтения и записи создают разные экземпляры, а монитор
 * файлового доступа - общий (static). Параллельные записи через один
 * экземпляр и чтения через другой не теряют платежи и не видят
 * частично записанный файл. Регрессия: убрать static у FILE_LOCK -
 * и тест падает (потери записей в read-modify-write).
 */
class JsonFilePaymentRepositoryImplConcurrencyTest {

    @TempDir
    Path storageDir;

    @Test
    void twoInstancesOverOneFileLoseNoSaves() throws Exception {
        JsonFilePaymentRepositoryImpl first = new JsonFilePaymentRepositoryImpl(storageDir);
        JsonFilePaymentRepositoryImpl second = new JsonFilePaymentRepositoryImpl(storageDir);

        int threadsPerInstance = 4;
        int savesPerThread = 50;

        ExecutorService pool = Executors.newFixedThreadPool(threadsPerInstance * 2);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int t = 0; t < threadsPerInstance; t++) {
                futures.add(pool.submit(() -> {
                    for (int i = 0; i < savesPerThread; i++) {
                        first.save(new Payment(UUID.randomUUID(), 1, LocalDateTime.now()));
                        second.findAll();
                    }
                }));
                futures.add(pool.submit(() -> {
                    for (int i = 0; i < savesPerThread; i++) {
                        second.save(new Payment(UUID.randomUUID(), 1, LocalDateTime.now()));
                        first.findAll();
                    }
                }));
            }
            for (Future<?> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        int expected = threadsPerInstance * 2 * savesPerThread;
        assertEquals(expected, first.findAll().size());
        assertEquals(expected, second.findAll().size());
    }
}
