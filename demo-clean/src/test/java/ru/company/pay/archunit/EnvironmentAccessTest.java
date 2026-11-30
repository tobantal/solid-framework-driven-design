package ru.company.pay.archunit;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import java.time.LocalDateTime;
import java.util.UUID;

import static com.tngtech.archunit.lang.conditions.ArchConditions.callMethod;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "ru.company.pay", importOptions = ImportOption.DoNotIncludeTests.class)
class EnvironmentAccessTest {

    // Правило 1: белый список - ядро зависит только от JDK
    // и собственных классов; любая сторонняя библиотека (Spring,
    // Jackson, slf4j, Lombok или новая) ловится без списка запретов
    @ArchTest
    static final ArchRule core_depends_only_on_jdk_and_own_classes =
            classes().that().resideInAPackage("..core..")
                    .should().onlyDependOnClassesThat()
                    .resideInAnyPackage("java..", "ru.company.pay.core..");

    // Правило 2: ядро не делает статических вызовов окружения -
    // часы, случайность, переменные окружения, выход из JVM
    @ArchTest
    static final ArchRule core_does_not_touch_environment =
            noClasses().that().resideInAPackage("..core..")
                    .should(callMethod(LocalDateTime.class, "now")
                            .or(callMethod(System.class, "currentTimeMillis"))
                            .or(callMethod(System.class, "nanoTime"))
                            .or(callMethod(Math.class, "random"))
                            .or(callMethod(UUID.class, "randomUUID"))
                            .or(callMethod(System.class, "getenv"))
                            .or(callMethod(System.class, "exit", int.class)));

    // Правило 3: ядро не обращается к вводу-выводу -
    // файлы, сеть, базы данных
    @ArchTest
    static final ArchRule core_does_not_do_io =
            noClasses().that().resideInAPackage("..core..")
                    .should().accessClassesThat()
                    .resideInAnyPackage("java.io..", "java.nio.file..", "java.net..",
                            "java.sql..", "javax.sql..", "java.rmi..");
}
