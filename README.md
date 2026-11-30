# SOLID при framework-driven design: держим ядро чистым

Демо-проекты к статье «SOLID при framework-driven design: держим ядро
чистым». Один и тот же сервис регистрации платежей в трёх состояниях:
сначала «как есть», потом после рефакторинга и, наконец, тот же
неперестроенный код с архитектурными тестами.

## Что внутри

| Папка | Состояние | Сборка | Результат |
| --- | --- | --- | --- |
| [`demo-dirty/`](demo-dirty) | сервис делает всё сам: бизнес-логика, Jackson, файлы, настройки, логирование | `mvn package` | зелёная, обычные тесты проходят |
| [`demo-clean/`](demo-clean) | ядро отделено от фреймворков: порты, адаптеры, composition root | `mvn package` | зелёная, 10 тестов, включая архитектурные правила |
| [`demo-dirty-archtest/`](demo-dirty-archtest) | тот же код, что в `demo-dirty/`, но с теми же архитектурными правилами, что в `demo-clean/` | `mvn package` | **красная**: сборка падает на правилах |

Три независимых Maven-проекта: общего `pom.xml` нет, каждый
собирается сам по себе.

## Как это смотреть

1. Откройте `demo-dirty/` и запустите `mvn package`. Тесты проходят,
   архитектурных проверок нет - нарушения модели никто не ловит.
2. Откройте `demo-clean/` и запустите `mvn package`. Ядро чистое,
   архитектурные правила зелёные.
3. Откройте `demo-dirty-archtest/` и запустите `mvn package`. Сборка
   упадёт: вывод покажет, что именно не так с ядром.

Вывод третьего проекта - тот же, что в статье:

```text
Constructor <ru.company.pay.core.PaymentService.<init>()> calls constructor
    <com.fasterxml.jackson.databind.ObjectMapper.<init>()> in (PaymentService.java:25)
Method <ru.company.pay.core.PaymentService.save(long)> calls method
    <org.slf4j.Logger.info(java.lang.String, java.lang.Object)> in (PaymentService.java:36)
Method <ru.company.pay.core.PaymentService.save(long)> calls method
    <java.time.LocalDateTime.now()> in (PaymentService.java:37)
Method <ru.company.pay.core.PaymentService.save(long)> calls method
    <java.util.UUID.randomUUID()> in (PaymentService.java:37)
Method <ru.company.pay.core.PaymentService.readAll()> calls method
    <java.nio.file.Files.readString(java.nio.file.Path)> in (PaymentService.java:65)
```

Каждая строка вывода - класс, метод и номер строки, где правило
сломано. Нарушения все в ядре (`core`): контроллер и точка входа
приложения под правила не попадают - там фреймворк законен.

## Требования

- JDK 17+
- Maven 3.6.3+ (требование Spring Boot 3.5)

Зависимости тянутся из Maven Central, ничего дополнительно настраивать
не нужно. Для корпоративной сети есть отдельные сборки тех же проектов
с внутренним репозиторием: они собираются через `mvnw`, Maven
скачивается автоматически.

## Что можно посмотреть в каждом проекте

- `demo-dirty/src/main/java/ru/company/pay/core/PaymentService.java` -
  класс, который делает всё: пишет и читает файл, генерирует id,
  берёт время, знает про настройки и про логирование.
- `demo-clean/src/main/java/ru/company/pay/core/` - то же самое, но
  портами: `AppClock`, `IdGenerator`, `AppLogger`, репозитории,
  настройки. Ни одной аннотации фреймворка.
- `demo-clean/src/main/java/ru/company/pay/infra/` - адаптеры портов:
  часы, UUID, slf4j, хранилище на Jackson и файлах.
- `demo-clean/src/main/java/ru/company/pay/config/PaymentConfiguration.java` -
  composition root: единственное место, где собирается граф объектов.
- `demo-clean/src/test/java/ru/company/pay/archunit/EnvironmentAccessTest.java` -
  архитектурные правила. В `demo-dirty-archtest/` лежит **тот же самый
  файл** - и он красный.

## О коде

Код здесь - иллюстрация к статье: несколько проектов, которые можно
наштамповать по аналогии. Смысл, разбор и обоснования - в тексте
статьи.

## Статья

<ссылка на статью>
