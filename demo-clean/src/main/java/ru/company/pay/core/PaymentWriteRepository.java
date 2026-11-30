package ru.company.pay.core;

/** Порт записи журнала платежей. */
public interface PaymentWriteRepository {

    Payment save(Payment payment);
}
