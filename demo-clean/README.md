# demo-clean

Демонстрационный «чистый» проект к методическому пособию по SOLID
(framework-driven design с границами). Тот же функционал, что в
`demo-dirty/`: сервис регистрации платежей фиксирует поступившие
суммы в журнале (файл) с номером и меткой времени, отдаёт «свежие»
записи.

## Сценарий

- `POST /payments` — тело `{"amount": 100}`: генерируется id (UUID)
  и метка времени, платёж дописывается в JSON-файл
  (каталог - `payments.storage-dir`); ответ - созданная запись.
- `GET /payments/recent` - платежи за последние N дней
  (`payments.recent-days`, по умолчанию 7).

## Структура (три кластера)

- `core/` - ядро: POJO и порты (интерфейсы) без аннотаций
  фреймворков и внешних импортов; бизнес-логика
  (`PaymentRegistrationServiceImpl`, `PaymentQueryServiceImpl`).
- `infra/` - адаптеры портов над технологиями: Jackson + Files
  (`infra/storage`), slf4j (`infra/slf4j`), системные часы
  (`infra/time`), UUID (`infra/id`).
- `web/` - тонкий REST-адаптер (`PaymentController`).
- `config/` - composition root (`PaymentConfiguration`): сборка
  бинов, `new` живёт только здесь.

## Стек

- Java 21, Spring Boot 3.5.x, сборка - Maven
- Spring MVC - REST-контроллер; Spring - только DI в composition root
- Jackson + `java.nio.file.Files` - файловое хранилище
  `payments.json` (внутри адаптера)
- slf4j/Logback - логирование (внутри адаптера)
- ArchUnit (test) - правила чистоты ядра в CI

## Сборка и запуск

```bash
mvn package
java -jar target/demo-clean-0.0.1-SNAPSHOT.jar
```

Тесты: `mvn test` - юнит-тесты ядра без контекста Spring, тесты
адаптеров (включая конкурентный доступ к файлу двумя экземплярами),
ArchUnit-правила чистоты ядра, интеграционный тест приложения.
