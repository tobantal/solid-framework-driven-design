package ru.company.pay.core;

/** Порт логирования. */
public interface AppLogger {

    void info(String message, Object... args);

    void error(String message, Object... args);
}
