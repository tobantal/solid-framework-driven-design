package ru.company.pay.core;

import java.time.LocalDateTime;
import java.util.UUID;

public record Payment(UUID id, long amount, LocalDateTime createdAt) {
}
