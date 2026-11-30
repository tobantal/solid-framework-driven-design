package ru.company.pay.infra.id;

import ru.company.pay.core.IdGenerator;

import java.util.UUID;

/** Адаптер генерации идентификаторов над UUID. */
public class UuidIdGeneratorImpl implements IdGenerator {

    @Override
    public UUID nextId() {
        return UUID.randomUUID();
    }
}
