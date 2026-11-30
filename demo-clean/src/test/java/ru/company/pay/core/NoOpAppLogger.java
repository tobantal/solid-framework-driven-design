package ru.company.pay.core;

public final class NoOpAppLogger implements AppLogger {

    public static final NoOpAppLogger INSTANCE = new NoOpAppLogger();

    private NoOpAppLogger() {
    }

    @Override
    public void info(String message, Object... args) {
    }

    @Override
    public void error(String message, Object... args) {
    }
}
