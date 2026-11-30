package ru.company.pay.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class InMemoryPaymentRepository implements PaymentReadRepository, PaymentWriteRepository {

    private final Map<UUID, Payment> storage = new HashMap<>();

    @Override
    public List<Payment> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Payment save(Payment payment) {
        storage.put(payment.id(), payment);
        return payment;
    }
}
