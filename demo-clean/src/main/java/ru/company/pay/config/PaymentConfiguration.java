package ru.company.pay.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.company.pay.core.AppClock;
import ru.company.pay.core.AppLoggerFactory;
import ru.company.pay.core.IdGenerator;
import ru.company.pay.core.PaymentQueryService;
import ru.company.pay.core.PaymentQueryServiceImpl;
import ru.company.pay.core.PaymentReadRepository;
import ru.company.pay.core.PaymentRegistrationService;
import ru.company.pay.core.PaymentRegistrationServiceImpl;
import ru.company.pay.core.PaymentSettings;
import ru.company.pay.core.PaymentSettingsImpl;
import ru.company.pay.core.PaymentWriteRepository;
import ru.company.pay.infra.id.UuidIdGeneratorImpl;
import ru.company.pay.infra.slf4j.Slf4jAppLoggerFactoryImpl;
import ru.company.pay.infra.storage.JsonFilePaymentRepositoryImpl;
import ru.company.pay.infra.time.SystemAppClockImpl;

import java.nio.file.Path;

/** Composition root: единственное место сборки графа и чтения настроек (@Value). */
@Configuration
public class PaymentConfiguration {

    @Bean
    AppLoggerFactory appLoggerFactory() {
        return new Slf4jAppLoggerFactoryImpl();
    }

    @Bean
    AppClock appClock() {
        return new SystemAppClockImpl();
    }

    @Bean
    IdGenerator idGenerator() {
        return new UuidIdGeneratorImpl();
    }

    @Bean
    PaymentSettings paymentSettings(@Value("${payments.recent-days:7}") int recentDays) {
        return new PaymentSettingsImpl(recentDays);
    }

    // Один класс адаптера закрывает оба порта, чтения и записи:
    // у каждого порта свой бин; когда тип не различает кандидатов,
    // выбор делает имя бина (binding по строковому имени)
    @Bean
    PaymentReadRepository paymentReadRepository(
            @Value("${payments.storage-dir:data}") String storageDir) {
        return new JsonFilePaymentRepositoryImpl(Path.of(storageDir));
    }

    @Bean
    PaymentWriteRepository paymentWriteRepository(
            @Value("${payments.storage-dir:data}") String storageDir) {
        return new JsonFilePaymentRepositoryImpl(Path.of(storageDir));
    }

    @Bean
    PaymentRegistrationService paymentRegistrationService(PaymentWriteRepository paymentWriteRepository,
                                                          AppClock clock,
                                                          IdGenerator idGenerator,
                                                          AppLoggerFactory loggerFactory) {
        return new PaymentRegistrationServiceImpl(paymentWriteRepository, clock, idGenerator, loggerFactory);
    }

    @Bean
    PaymentQueryService paymentQueryService(PaymentReadRepository paymentReadRepository,
                                            AppClock clock,
                                            PaymentSettings settings,
                                            AppLoggerFactory loggerFactory) {
        return new PaymentQueryServiceImpl(paymentReadRepository, clock, settings, loggerFactory);
    }
}
