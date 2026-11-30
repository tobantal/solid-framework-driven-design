package ru.company.pay.core;

import java.util.List;

/** Use case запроса: свежие платежи за последние recentDays дней. */
public interface PaymentQueryService {

    List<Payment> findRecent();
}
