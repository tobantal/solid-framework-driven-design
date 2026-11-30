package ru.company.pay.core;

import java.util.UUID;

/** Порт генерации идентификаторов записей. */
public interface IdGenerator {

    UUID nextId();
}
