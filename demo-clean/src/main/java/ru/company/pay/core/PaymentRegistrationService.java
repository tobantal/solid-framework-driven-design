package ru.company.pay.core;

/** Use case регистрации платежа: номер, метка времени, запись в журнал. */
public interface PaymentRegistrationService {

    Payment save(long amount);
}
