# Фінальна перевірка

Дата: 2026-12-05

## Перевірка в новому каталозі

```
git clone lab8-bankrefactoring Lab8_check
cd Lab8_check
git switch lab8/hermes-refactoring
mvn clean test
```

```
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in AccountDescriptionTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in OverdraftFeePolicyTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0 -- in CustomerTest
[INFO] Tests run: 30, Failures: 0, Errors: 0, Skipped: 0 -- in CustomerWithdrawCharacterizationTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0 -- in AccountBankchargeCharacterizationTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0 -- in AccountTest
[INFO]
[INFO] Tests run: 63, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

## Тести

| Тестовий клас | Запусків | Призначення |
| --- | --- | --- |
| AccountTest | 5 | вихідні сценарії Account |
| CustomerTest | 12 | вихідні сценарії Customer |
| CustomerWithdrawCharacterizationTest | 30 | матриця withdraw, валюта, нульовий баланс, перехід через нуль, сума 0 і від’ємна сума |
| AccountBankchargeCharacterizationTest | 4 | bankcharge() для normal і premium |
| AccountDescriptionTest | 6 | точні рядки описів |
| OverdraftFeePolicyTest | 6 | правила комісії овердрафту |
| Разом | 63 | |

Гілка lab8/account-tier: 67 тестів (+4 AccountTierTest), BUILD SUCCESS.

## Гілки

| Гілка | Призначення |
| --- | --- |
| master | вихідний код з Додатка А |
| lab8/hermes-refactoring | основна робота |
| compare/ide | перейменування засобами IDE |
| compare/hermes | перейменування через Hermes |
| lab8/account-tier | додаткове завдання 5.6: enum AccountTier |

## Контрольний список

| Перевірка | Результат |
| --- | --- |
| `git diff --check` | без зауважень |
| `git status` | nothing to commit, working tree clean |
| 17 вихідних сценаріїв виконуються | так |
| контрольний приклад -20.25 | так |
| публічний API Account, Customer, AccountType не змінено | так, додано лише package-private методи |
| double не замінено на BigDecimal | так |
| нові класи без package | так |
| у репозиторії немає .env, target/, .idea/, API-ключів | так |
| коментарі в production-коді | вилучено разом із рефакторингом withdraw; залишився лише `// use only to create companies` з оригіналу |
