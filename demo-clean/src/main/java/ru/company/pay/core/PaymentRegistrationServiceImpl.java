package ru.company.pay.core;

/** POJO-реализация use case регистрации платежа. */
public class PaymentRegistrationServiceImpl implements PaymentRegistrationService {

    private final PaymentWriteRepository writeRepository;
    private final AppClock clock;
    private final IdGenerator idGenerator;
    private final AppLogger log;

    public PaymentRegistrationServiceImpl(PaymentWriteRepository writeRepository,
                                          AppClock clock,
                                          IdGenerator idGenerator,
                                          AppLoggerFactory loggerFactory) {
        this.writeRepository = writeRepository;
        this.clock = clock;
        this.idGenerator = idGenerator;
        this.log = loggerFactory.getLogger(getClass());
    }

    @Override
    public Payment save(long amount) {
        log.info("Saving payment, amount = {}", amount);
        Payment payment = new Payment(idGenerator.nextId(), amount, clock.now());
        writeRepository.save(payment);
        log.info("Payment {} saved", payment.id());
        return payment;
    }
}
