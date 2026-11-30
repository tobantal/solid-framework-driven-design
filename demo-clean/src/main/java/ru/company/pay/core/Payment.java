package ru.company.pay.core;

import java.time.LocalDateTime;
import java.util.UUID;

/** Платёж - запись журнала: идентификатор, сумма, время регистрации. */
public record Payment(UUID id, long amount, LocalDateTime createdAt) {
}
