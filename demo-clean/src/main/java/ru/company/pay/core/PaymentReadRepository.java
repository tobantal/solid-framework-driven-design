package ru.company.pay.core;

import java.util.List;

/** Порт чтения журнала платежей. */
public interface PaymentReadRepository {

    List<Payment> findAll();
}
