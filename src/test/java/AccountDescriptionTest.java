import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountDescriptionTest {

    private static final String IBAN = "RO023INGB434321431241";

    @Test
    void daysOverdrawnDescriptionKeepsSpacesAndOrder() {
        Customer customer = person(account(false, 9, IBAN, -10.0));
        assertEquals("danix dan Account: IBAN: RO023INGB434321431241, Days Overdrawn: 9",
                customer.printCustomerDaysOverdrawn());
    }

    @Test
    void moneyDescriptionUsesDoubleToString() {
        Customer customer = person(account(false, 0, IBAN, -20.25));
        assertEquals("danix dan Account: IBAN: RO023INGB434321431241, Money: -20.25",
                customer.printCustomerMoney());
    }

    @Test
    void largeMoneyIsPrintedInScientificNotation() {
        Customer customer = person(account(true, 0, IBAN, 12345678.9));
        assertEquals("Account: IBAN: RO023INGB434321431241, Money: 1.23456789E7, Account type: premium",
                customer.printCustomerAccount());
    }

    @Test
    void missingIbanIsPrintedAsNull() {
        Customer customer = person(account(false, 3, null, 0.0));
        assertEquals("Account: IBAN: null, Money: 0.0, Account type: normal",
                customer.printCustomerAccount());
    }

    @Test
    void companyWithoutSurnamePrintsNullInFullName() {
        Account account = account(false, 2, IBAN, 34.0);
        Customer company = new Customer("company", "company@mail.com", account, 0.50);
        account.setCustomer(company);
        assertEquals("company null Account: IBAN: RO023INGB434321431241, Days Overdrawn: 2",
                company.printCustomerDaysOverdrawn());
        assertEquals("company null Account: IBAN: RO023INGB434321431241, Money: 34.0",
                company.printCustomerMoney());
    }

    @Test
    void accountPrintsCustomerNameAndEmail() {
        Account account = account(false, 2, IBAN, 34.0);
        Customer company = new Customer("company", "company@mail.com", account, 0.50);
        account.setCustomer(company);
        assertEquals("company company@mail.com", account.printCustomer());
    }

    private Account account(boolean premium, int daysOverdrawn, String iban, double money) {
        Account account = new Account(new AccountType(premium), daysOverdrawn);
        account.setIban(iban);
        account.setMoney(money);
        account.setCurrency("EUR");
        return account;
    }

    private Customer person(Account account) {
        Customer customer = new Customer("danix", "dan", "dan@mail.com", CustomerType.PERSON, account);
        account.setCustomer(customer);
        return customer;
    }
}
