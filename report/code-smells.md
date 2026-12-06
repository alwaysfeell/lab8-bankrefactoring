# Code smells моделі банківських рахунків

Діагностику виконано запитом до Hermes (gemini-3.8-flash) з п. 4.3 методички без редагування файлів. Перед аналізом Hermes самостійно запустив mvn test і навів фактичний результат: 17 тестів (AccountTest – 5, CustomerTest – 12), 0 помилок. Відповідь перевірено вручну і відредаговано.

| № | Недолік | Файл / метод | Свідчення | Наслідок | Безпечний рефакторинг | Ризик для поведінки | Потрібний тест | Рішення |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Duplicated Code | Customer.withdraw() | `account.setMoney(account.getMoney() - sum)` повторюється 4 рази, умова `account.getMoney() < 0` 4 рази | зміна правила вимагає правок у 4 місцях | Extract Method, Consolidate Duplicate Conditional Fragments | зміна порядку операцій double | матриця 8 сценаріїв, нульовий баланс | застосовано (5.3) |
| 2 | Long Method | Customer.withdraw() | 46 рядків, if + 2 switch + 4 вкладені if | важко перевірити всі гілки | Extract Method, Decompose Conditional | пропуск гілки PERSON/COMPANY | матриця 8 сценаріїв | застосовано (5.3) |
| 3 | Switch Statements / OCP | Customer.withdraw() | switch (customerType) двічі, всередині if premium | новий тип клієнта змушує змінювати Customer | Replace Conditional with Polymorphism / Strategy | зміна коефіцієнтів 0.5 і /2 | матриця, тести стратегій | застосовано (5.5) |
| 4 | Divergent Change / SRP | Customer | профіль клієнта, розрахунок списання і форматування описів в одному класі | зміни з різних причин торкаються одного класу | Extract Class, Move Method | зміна API | усі тести Customer | частково: розрахунок у стратегіях, описи в Account |
| 5 | Feature Envy | Customer.printCustomerDaysOverdrawn(), printCustomerMoney(), printCustomerAccount() | методи читають getIban(), getMoney(), getDaysOverdrawn(), getType() з Account | Customer залежить від деталей Account | Move Method | зміна пробілів, порядку полів | тести точних рядків | застосовано (5.4) |
| 6 | Inappropriate Intimacy | Account.printCustomer() / Customer | Account читає getName(), getEmail() клієнта, Customer читає поля Account | двонаправлена залежність | делегування: Account.printCustomer() → Customer.describeContact() | зміна формату | AccountTest.testPrintCustomer, accountPrintsCustomerNameAndEmail | застосовано (5.4) |
| 7 | Duplicated Code | Customer.printCustomerDaysOverdrawn(), printCustomerMoney() | однаковий `name + " " + surname + " "` | розбіжність формату імені | Extract Method fullName() | зайвий/відсутній пробіл | тести точних рядків | застосовано (5.4) |
| 8 | Primitive Obsession | Account.money, Account.currency | double + String | немає контролю валюти і точності | Introduce Value Object MoneyAmount | нова семантика округлення | окрема гілка | обґрунтовано відмовлено (5.6) |
| 9 | Data Clumps | Account.money + currency, withdraw(sum, currency) | сума і валюта передаються та зберігаються окремо | перевірка валюти розкидана | Extract Class Money | зміна публічного API | окрема гілка | обґрунтовано відмовлено (5.6) |
| 10 | Lazy Class | AccountType | обгортка одного boolean | зайвий клас | enum AccountTier або Inline Class | зміна toString(), конструктора | AccountTierTest | застосовано в окремій гілці lab8/account-tier |
| 11 | Comments | Customer.withdraw() | `// we are in overdraft` повторює `getMoney() < 0` | коментарі застарівають | самодокументовані назви | немає | — | застосовано (5.3) |

## Коефіцієнти Customer.withdraw

Списання в овердрафті: `(money - sum) - sum * overdraftFee * k`.

| CustomerType | AccountType | overdraftFee | k | Комісія для sum = 10 |
| --- | --- | --- | --- | --- |
| PERSON | normal | 0.20 | 1 | 2.0 |
| PERSON | premium | 0.10 | 1 | 1.0 |
| COMPANY | normal | 0.20 | companyOverdraftDiscount | 1.0 при 0.5 |
| COMPANY | premium | 0.10 | companyOverdraftDiscount / 2 | 0.25 при 0.5 |

Якщо `money >= 0`, комісія не нараховується: `money - sum`.

## Залежності Customer / Account

- Customer → Account: withdraw() читає getCurrency(), getType(), getMoney(), overdraftFee() і викликає setMoney(); print-методи читають getIban(), getMoney(), getDaysOverdrawn(), getType().
- Account → Customer: printCustomer() читає getName(), getEmail().
- Account → AccountType: bankcharge(), overdraftFee().

## Прогалини в тестах, знайдені Hermes

| № | Прогалина | Рішення |
| --- | --- | --- |
| 1 | виняток при неправильній валюті не покритий | додано характеристичний тест (4 комбінації) |
| 2 | нульовий баланс (getMoney() == 0) | додано тест: 0.0 → -10.0 без комісії |
| 3 | перехід через нуль: +5.0, зняття 10 → -5.0 без комісії, бо умова getMoney() < 0 перевіряється до списання | додано тест (4 комбінації) |
| 4 | сума 0 і від’ємна сума | додано характеристичні тести без нових правил |
| 5 | COMPANY з companyOverdraftDiscount за замовчуванням 1 | відхилено після перевірки: конструктор компанії завжди задає знижку, а значення 1 за замовчуванням має лише PERSON, для якого воно не використовується |
| 6 | print-методи для компанії (surname == null → "company null Account: ...") | додано тест точних рядків |
| 7 | Account.bankcharge() для normal-рахунку не покритий | додано тест: важливо, бо в порівняльному експерименті перейменовується overdraftCharge(), на якому тримається bankcharge() |

## Пропозиції Hermes, які не прийнято

| Пропозиція | Причина відмови |
| --- | --- |
| Крок 6 плану: перенести списання в Account.withdraw(sum, currency, feeMultiplier) | новий публічний метод Account і перенесення правил комісії в рахунок виходять за межі завдань ЛР; AGENTS.md забороняє мовчки змінювати публічні API |
| Anemic Account як окремий недолік | визнано, але лікується тим самим кроком 6, тому відкладено |

## Погоджений план

1. Міграція тестів на JUnit Jupiter без зміни сценаріїв.
2. Характеристичні тести withdraw: 8 рядків матриці, неправильна валюта, нульовий баланс, перехід через нуль, сума 0 і від’ємна сума; тест bankcharge() для normal і premium.
3. Extract Method у withdraw без зміни коефіцієнтів і порядку обчислень.
4. Тести точних рядків, потім Move Method для описів рахунку.
5. Стратегія комісії овердрафту замість switch.
6. Аналіз MoneyAmount і AccountTier без редагування; AccountTier у окремій гілці.
7. Порівняння IDE і Hermes на перейменуванні приватного методу.
