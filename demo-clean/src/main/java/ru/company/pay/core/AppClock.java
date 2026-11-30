package ru.company.pay.core;

import java.time.LocalDateTime;

/** Порт времени. */
public interface AppClock {

    /** Текущее время, обрезанное до миллисекунд. */
    LocalDateTime now();
}
