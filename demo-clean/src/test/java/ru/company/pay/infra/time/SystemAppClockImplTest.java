package ru.company.pay.infra.time;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SystemAppClockImplTest {

    private final SystemAppClockImpl clock = new SystemAppClockImpl();

    @Test
    void nowIsTruncatedToMilliseconds() {
        String text = clock.now().toString();
        int dot = text.indexOf('.');
        int fractionDigits = dot < 0 ? 0 : text.length() - dot - 1;

        assertTrue(fractionDigits <= 3,
                "контракт порта: не более 3 цифр дробной части, получено: " + text);
    }
}
