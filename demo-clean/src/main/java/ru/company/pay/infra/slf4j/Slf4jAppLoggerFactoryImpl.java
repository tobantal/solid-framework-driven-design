package ru.company.pay.infra.slf4j;

import ru.company.pay.core.AppLogger;
import ru.company.pay.core.AppLoggerFactory;

/** Адаптер фабрики логгеров над slf4j. */
public class Slf4jAppLoggerFactoryImpl implements AppLoggerFactory {

    @Override
    public AppLogger getLogger(Class<?> type) {
        return new Slf4jAppLoggerImpl(type);
    }
}
