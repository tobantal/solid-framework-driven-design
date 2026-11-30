package ru.company.pay.infra.slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.company.pay.core.AppLogger;

/** Адаптер логирования над slf4j. */
public class Slf4jAppLoggerImpl implements AppLogger {

    private final Logger delegate;

    public Slf4jAppLoggerImpl(Class<?> type) {
        this.delegate = LoggerFactory.getLogger(type);
    }

    @Override
    public void info(String message, Object... args) {
        delegate.info(message, args);
    }

    @Override
    public void error(String message, Object... args) {
        delegate.error(message, args);
    }
}
