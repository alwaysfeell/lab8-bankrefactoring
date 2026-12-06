# Порівняння: рефакторинг в IDE і через Hermes

Завдання: Rename Method – приватний `Account.overdraftCharge()` перейменувати на `overdraftDaysCharge()`, щоб назва не плуталась з комісією овердрафту при знятті (`OverdraftFeePolicy.overdraftCharge`).

Обидві гілки створено від коміту `docs: design decisions for MoneyAmount and AccountTier`:

```
git switch -c compare/ide <commit-sha>
git switch -c compare/hermes <commit-sha>
```

## IDE

IntelliJ IDEA: курсор на назві методу → Refactor → Rename (Shift+F6) → `overdraftDaysCharge`. Опції «Search in comments and strings» і «Search for text occurrences» вимкнені.

## Hermes

Модель gemini-3.5-flash-lite (low). Промпт:

```
Перейменуй приватний метод Account.overdraftCharge() на overdraftDaysCharge().
Змінюй тільки src/main/java/Account.java. Не змінюй інших методів і тестів.
Покажи diff, запусти mvn clean test і наведи фактичний результат.
```

Дії агента: читання Account.java, невдала спроба Grep (помилка regex), пошук файлів, git status і mvn clean test до змін, два окремі текстові патчі (виклик і оголошення), git diff, повторний mvn clean test.

## Результати

| Критерій | IDE | Hermes |
| --- | --- | --- |
| Файли/рядки diff | 1 файл (Account.java), +2 / −2 | 1 файл (Account.java), +2 / −2 |
| Ідентичність | index b638126..7624ff6 | index b638126..7624ff6 – побайтово той самий файл |
| Результат JUnit | Tests run: 63, Failures: 0, Errors: 0, Skipped: 0 | Tests run: 63, Failures: 0, Errors: 0, Skipped: 0 |
| Ручне виправлення | не потрібне | не потрібне |
| Час виконання | ≈ 1 хв | ≈ 2 хв (виконання агентом без урахування написання промпту) |
| Ризики і пояснення | перейменування за синтаксичним деревом: виклик пропустити неможливо, однойменний OverdraftFeePolicy.overdraftCharge не зачіпається; текстові збіги вимкнені | перейменування текстовими патчами: однойменний метод інтерфейсу OverdraftFeePolicy міг бути зачеплений, тому область змін обмежено одним файлом і diff переглянуто вручну; витрачає квоту Free tier (кілька викликів моделі) |

## Висновок

Для механічного перейменування обидва способи дали однаковий результат, але IDE швидша, детермінована і не витрачає квоту. Hermes коректно виконав чітко обмежене завдання, проте лише завдяки явному обмеженню області змін; для складніших змін (кроки 5.2–5.5) агент без нагляду змінював тести, публічний API і підганяв код під тести. Агент корисніший для аналізу та діагностики, ніж для механічних дій.
