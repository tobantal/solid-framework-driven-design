package ru.company.pay.core;

import java.time.LocalDateTime;
import java.util.List;

/** POJO-реализация use case запроса свежих платежей. */
public class PaymentQueryServiceImpl implements PaymentQueryService {

    private final PaymentReadRepository readRepository;
    private final AppClock clock;
    private final PaymentSettings settings;
    private final AppLogger log;

    public PaymentQueryServiceImpl(PaymentReadRepository readRepository,
                                   AppClock clock,
                                   PaymentSettings settings,
                                   AppLoggerFactory loggerFactory) {
        this.readRepository = readRepository;
        this.clock = clock;
        this.settings = settings;
        this.log = loggerFactory.getLogger(getClass());
    }

    @Override
    public List<Payment> findRecent() {
        LocalDateTime threshold = clock.now().minusDays(settings.recentDays());
        List<Payment> recent = readRepository.findAll().stream()
                .filter(payment -> payment.createdAt().isAfter(threshold))
                .toList();
        log.info("Found {} recent payments for last {} days", recent.size(), settings.recentDays());
        return recent;
    }
}
