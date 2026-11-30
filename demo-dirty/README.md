# demo-dirty

Демонстрационный «грязный» проект к методическому пособию по SOLID
(framework-driven design с грязным ядром). Сервис **регистрации
платежей**: фиксирует поступившие суммы в журнале (файл) с номером и
меткой времени, отдаёт «свежие» записи. Плательщик и счета не
моделируются.

## Сценарий

- `POST /payments` — тело `{"amount": 100}`: генерируется id (UUID)
  и метка времени, платёж дописывается в JSON-файл
  (каталог - `payments.storage-dir`); ответ - созданная запись.
- `GET /payments/recent` - платежи за последние N дней
  (`payments.recent-days`, по умолчанию 7).

## Структура

- `core/` - ядро: `PaymentService` (рядом `Payment`). Вся логика и
  все обращения к библиотекам и окружению - в одном классе: Jackson,
  `java.nio.file.Files`, `@Value` в полях, `@Slf4j`,
  `LocalDateTime.now()`, `UUID.randomUUID()`. Портов и адаптеров нет.
- `web/` - REST-контроллер (`PaymentController`), зависимость на
  сервис через `@Autowired`.
- корень - `PaymentApplication`, точка входа.

Ядро выделено по пакетам, но не чистое - это и есть предмет
демонстрации. «Чистый» вариант того же функционала - `demo-clean/`.

## Стек

- Java 21, Spring Boot 3.5.x, сборка - Maven
- Spring MVC - REST-контроллер, сборка `@Service`/`@Autowired`,
  настройки `@Value` в полях сервиса
- Jackson (`ObjectMapper`) - сериализация журнала платежей
- Lombok `@Slf4j` + Logback (slf4j) - логирование
- `java.nio.file.Files` - файловое хранилище `payments.json`

## Сборка и запуск

```bash
mvn package
java -jar target/demo-dirty-0.0.1-SNAPSHOT.jar
```

Тест: `mvn test` (интеграционный, `@SpringBootTest` + `@TempDir`).
