# Рішення щодо Primitive Obsession, Data Clumps і Lazy Class

Аналіз виконано запитом до Hermes з п. 5.6 (без редагування файлів). Рішення ухвалено студентом.

## 1. MoneyAmount для money + currency

| Критерій | Оцінка |
| --- | --- |
| Вигода | сума і валюта зберігаються разом; перевірку валюти можна перенести в value object; менше Data Clumps у withdraw(sum, currency) |
| Ризики | заміна double на BigDecimal змінює результати (-20.25 залишиться, але 0.1 + 0.2 та округлення поводитимуться інакше); потрібні правила масштабу й округлення; рядок `Money: 34.0` у printCustomerMoney() зміниться, якщо використати BigDecimal.toString() |
| Зміна публічного API | getMoney(), setMoney(double), getCurrency(), setCurrency(String), withdraw(double, String) — 5 публічних методів, які використовують усі тести |
| План міграції | окрема гілка; MoneyAmount(double value, String currency) без BigDecimal; Account зберігає MoneyAmount, старі методи — адаптери; нові тести на equals/hashCode і перевірку валюти; BigDecimal — лише після окремих вимог щодо округлення |
| Тести | матриця withdraw, тести точних рядків, нові MoneyAmountTest |
| Рішення | **обґрунтовано відмовлено** в межах ЛР 8 |

Обґрунтування: у моделі одна валюта на рахунок і жодних конвертацій. Value object без BigDecimal лише переніс би перевірку валюти, але змусив би тримати 5 методів-адаптерів. З BigDecimal це вже зміна контракту, а методичка прямо забороняє її без явних вимог. Очікувана вигода менша за складність.

## 2. AccountType(boolean premium) → enum AccountTier

| Критерій | Оцінка |
| --- | --- |
| Вигода | явні значення NORMAL і PREMIUM замість boolean; новий тариф додається константою; toString() дає ті самі "normal" і "premium" |
| Ризики | toString() має повертати рядки в нижньому регістрі незалежно від локалі; конструктор AccountType(boolean) використовують усі тести; Account і CompanyOverdraftFeePolicy викликають isPremium() |
| Зміна публічного API | без видалень: AccountType(boolean) залишається, додаються AccountType(AccountTier), getTier() і публічний enum AccountTier |
| План міграції | 1) enum AccountTier з isPremium() і toString(Locale.ROOT); 2) AccountType зберігає AccountTier, старий конструктор — адаптер; 3) у наступних кроках перевести клієнтів на getTier(); 4) лише потім вирішувати, чи видаляти AccountType |
| Тести | AccountTierTest: відображення boolean → tier, toString(), bankcharge() і overdraftFee() через новий конструктор; усі попередні тести без змін |
| Рішення | **застосовано в окремій гілці** lab8/account-tier |

Обґрунтування: зміна локальна, не торкається double, округлення чи бізнес-правил, а старий API зберігається адаптером. Повне видалення AccountType (Inline Class) відкладено, бо його використовують усі тести й конструктор Account.

## Підсумкова таблиця

| Недолік | Техніка | Статус |
| --- | --- | --- |
| Duplicated Code, Long Method, Comments | Extract Method, Consolidate Duplicate Conditional Fragments | застосовано |
| Feature Envy, Inappropriate Intimacy | Move Method, делегування | застосовано |
| Switch Statements | Replace Conditional with Polymorphism (OverdraftFeePolicy) | застосовано |
| Divergent Change | розподіл між Customer, Account і стратегіями | частково застосовано |
| Primitive Obsession, Data Clumps | MoneyAmount | обґрунтовано відмовлено |
| Lazy Class | enum AccountTier | застосовано в окремій гілці |
