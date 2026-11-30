package ru.company.pay.infra.time;

import ru.company.pay.core.AppClock;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** Адаптер системных часов; обрезает время до миллисекунд (контракт порта AppClock). */
public class SystemAppClockImpl implements AppClock {

    @Override
    public LocalDateTime now() {
        return LocalDateTime.now(Clock.systemDefaultZone())
                .truncatedTo(ChronoUnit.MILLIS);
    }
}
