# Baseline: вихідний стан ЛР 8

Дата: 2026-12-05

Коміт: `chore: initial code of lab 8` (гілка master)

## Середовище

| Компонент | Версія |
| --- | --- |
| ОС | Windows 11 Pro |
| Java | Eclipse Temurin JDK 21.0.13 LTS |
| Apache Maven | 3.10.0 |
| Git | 2.56.0.windows.2 |
| maven.compiler.release | 17 (стартовий pom.xml) |
| Тестова бібліотека | junit:junit 4.13.2 (hamcrest-core 1.3 транзитивно) |
| maven-compiler-plugin | 3.14.0 |
| maven-surefire-plugin | 3.5.5 |

## Команди

```
java -version
mvn -version
mvn clean test
```

## Результат mvn clean test

```
[INFO] /src/test/java/AccountTest.java: Some input files use or override a deprecated API.
[INFO] /src/test/java/AccountTest.java: Recompile with -Xlint:deprecation for details.
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running CustomerTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0 -- in CustomerTest
[INFO] Running AccountTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0 -- in AccountTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

| Тестовий клас | @Test | Пройдено | Провалено | Пропущено |
| --- | --- | --- | --- | --- |
| AccountTest | 5 | 5 | 0 | 0 |
| CustomerTest | 12 | 12 | 0 | 0 |
| Разом | 17 | 17 | 0 | 0 |

## Зауваження

- Попередження компілятора про застарілий `org.junit.Assert.assertThat` очікуване і не є помилкою.
- Усі класи розміщено в пакеті за замовчуванням, як в оригіналі.
- Код з Додатка А перенесено без змін, разом із коментарями в `Customer.withdraw()`.
