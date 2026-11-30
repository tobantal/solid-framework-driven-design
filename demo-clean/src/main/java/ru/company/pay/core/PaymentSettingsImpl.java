package ru.company.pay.core;

/** Настройки ядра: иммутабельная реализация, создаётся в composition root. */
public class PaymentSettingsImpl implements PaymentSettings {

    private final int recentDays;

    public PaymentSettingsImpl(int recentDays) {
        this.recentDays = recentDays;
    }

    @Override
    public int recentDays() {
        return recentDays;
    }
}
