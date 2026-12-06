# Матриця поведінки Customer.withdraw

Тест: `src/test/java/CustomerWithdrawCharacterizationTest.java`. Рахунок: IBAN RO023INGB434321431241, валюта EUR, daysOverdrawn 9. Компанія створюється конструктором для компаній з companyOverdraftDiscount = 0.5.

Колонку «Після рефакторингу» заповнено після комітів `refactor: extract withdrawal calculation` і `refactor: replace fee conditionals with overdraft fee policy`: ті самі тести запускались без змін, і всі значення збіглися з вихідним кодом.

## Основна матриця (зняття 10 EUR)

| № | CustomerType | AccountType | Баланс до | Зняття | Баланс після (вихідний код) | Після рефакторингу |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | PERSON | normal | 34.0 | 10 EUR | 24.0 | 24.0 |
| 2 | PERSON | normal | -10.0 | 10 EUR | -22.0 | -22.0 |
| 3 | PERSON | premium | 34.0 | 10 EUR | 24.0 | 24.0 |
| 4 | PERSON | premium | -10.0 | 10 EUR | -21.0 | -21.0 |
| 5 | COMPANY, discount=0.5 | normal | 34.0 | 10 EUR | 24.0 | 24.0 |
| 6 | COMPANY, discount=0.5 | normal | -10.0 | 10 EUR | -21.0 | -21.0 |
| 7 | COMPANY, discount=0.5 | premium | 34.0 | 10 EUR | 24.0 | 24.0 |
| 8 | COMPANY, discount=0.5 | premium | -10.0 | 10 EUR | -20.25 | -20.25 |

Контрольний приклад: рядок 8 = (-10 - 10) - 10 · 0.10 · 0.5 / 2 = -20 - 0.25 = -20.25 (не -20.5 і не -21.0).

## Неправильна валюта (зняття 10 USD)

| CustomerType | AccountType | Баланс до | Виняток | Повідомлення | Баланс після |
| --- | --- | --- | --- | --- | --- |
| PERSON | normal | 34.0 | RuntimeException | Can't extract withdraw USD | 34.0 |
| PERSON | premium | -10.0 | RuntimeException | Can't extract withdraw USD | -10.0 |
| COMPANY | normal | -10.0 | RuntimeException | Can't extract withdraw USD | -10.0 |
| COMPANY | premium | 34.0 | RuntimeException | Can't extract withdraw USD | 34.0 |

## Нульовий баланс (гілка «не в овердрафті»)

| CustomerType | AccountType | Баланс до | Зняття | Баланс після |
| --- | --- | --- | --- | --- |
| PERSON | normal | 0.0 | 10 EUR | -10.0 |
| PERSON | premium | 0.0 | 10 EUR | -10.0 |
| COMPANY | normal | 0.0 | 10 EUR | -10.0 |
| COMPANY | premium | 0.0 | 10 EUR | -10.0 |

## Перехід через нуль (додатний баланс, зняття більше за баланс)

Прогалину знайшов Hermes під час діагностики: умова `getMoney() < 0` перевіряється до списання, тому рахунок може піти в мінус без комісії.

| CustomerType | AccountType | Баланс до | Зняття | Баланс після |
| --- | --- | --- | --- | --- |
| PERSON | normal | 5.0 | 10 EUR | -5.0 |
| PERSON | premium | 5.0 | 10 EUR | -5.0 |
| COMPANY | normal | 5.0 | 10 EUR | -5.0 |
| COMPANY | premium | 5.0 | 10 EUR | -5.0 |

## Сума 0 і від’ємна сума (характеристика, контракт не змінювався)

| CustomerType | AccountType | Баланс до | Зняття | Баланс після | Пояснення |
| --- | --- | --- | --- | --- | --- |
| PERSON | normal | 34.0 | 0 | 34.0 | без змін |
| PERSON | normal | -10.0 | 0 | -10.0 | комісія 0 |
| COMPANY | premium | -10.0 | 0 | -10.0 | комісія 0 |
| PERSON | normal | 34.0 | -10 | 44.0 | від’ємне зняття поповнює рахунок |
| PERSON | normal | -10.0 | -10 | 2.0 | (-10 + 10) + 10 · 0.20 |
| PERSON | premium | -10.0 | -10 | 1.0 | (-10 + 10) + 10 · 0.10 |
| COMPANY | normal | -10.0 | -10 | 1.0 | (-10 + 10) + 10 · 0.20 · 0.5 |
| COMPANY | premium | -10.0 | -10 | 0.25 | (-10 + 10) + 10 · 0.10 · 0.5 / 2 |

Від’ємна сума в овердрафті дає від’ємну «комісію», тобто клієнт отримує нарахування. Це особливість вихідного коду; заборона від’ємного зняття є зміною контракту і не виконувалась.

## Додаткові характеристики

| Сценарій | Результат |
| --- | --- |
| COMPANY, discount=0.25, premium, -10.0, 10 EUR | -20.125 |
| customerType = null, normal, 34.0, 10 EUR | NullPointerException, баланс 34.0 без змін |

Другий рядок фіксує, що у вихідному коді switch по null виконується навіть без овердрафту. Щоб зберегти цей момент виникнення винятку, у рефакторингу правило комісії вибирається до перевірки балансу.

## Підсумок запусків

| Набір | Запусків |
| --- | --- |
| withdrawTenEuroFollowsFeeMatrix | 8 |
| wrongCurrencyThrowsAndKeepsBalance | 4 |
| zeroBalanceUsesNotOverdraftBranch | 4 |
| positiveBalanceCrossingZeroHasNoFee | 4 |
| zeroAndNegativeSumsAreCharacterizedWithoutNewRules | 8 |
| companyDiscountIsAppliedOnlyToFeePart | 1 |
| nullCustomerTypeFailsEvenWithoutOverdraft | 1 |
| Разом | 30 |

## Account.bankcharge()

Тест: `src/test/java/AccountBankchargeCharacterizationTest.java`. Вихідні тести покривали лише premium-рахунок; гілку normal додано за зауваженням Hermes.

| AccountType | daysOverdrawn | bankcharge() | Розрахунок |
| --- | --- | --- | --- |
| normal | 0 | 4.5 | 4.5 + 0 · 1.75 |
| normal | 9 | 20.25 | 4.5 + 9 · 1.75 |
| premium | 7 | 14.5 | 4.5 + 10 |
| premium | 8 | 15.5 | 4.5 + 10 + (8 - 7) · 1.0 |

Під час фіксації (коміт `test: characterize withdraw scenarios`): Tests run: 51, Failures: 0, Errors: 0, Skipped: 0, BUILD SUCCESS (17 вихідних + 30 характеристичних withdraw + 4 bankcharge).

Після `refactor: replace fee conditionals with overdraft fee policy`: Tests run: 63, Failures: 0, Errors: 0, Skipped: 0, BUILD SUCCESS; жоден характеристичний тест не змінювався.
