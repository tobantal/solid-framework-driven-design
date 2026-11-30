package ru.company.pay.core;

/** Порт фабрики логгеров: выдаёт логгер по классу. */
public interface AppLoggerFactory {

    AppLogger getLogger(Class<?> type);
}
