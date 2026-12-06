import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomerTest {

    private static final double DELTA = 1e-9;

    @Test
    void testWithdrawPersonWithNormalAccount() {
        Account account = getAccountByTypeAndMoney(false, 34.0);
        Customer customer = getPersonCustomer(account);
        customer.withdraw(10, "EUR");
        assertEquals(24.0, account.getMoney(), DELTA);
    }

    @Test
    void testWithdrawPersonWithNormalAccountAndOverdraft() {
        Account account = getAccountByTypeAndMoney(false, -10.0);
        Customer customer = getPersonCustomer(account);
        customer.withdraw(10, "EUR");
        assertEquals(-22.0, account.getMoney(), DELTA);
    }

    @Test
    void testWithdrawPersonWithPremiumAccount() {
        Account account = getAccountByTypeAndMoney(true, 34.0);
        Customer customer = getPersonCustomer(account);
        customer.withdraw(10, "EUR");
        assertEquals(24.0, account.getMoney(), DELTA);
    }

    @Test
    void testWithdrawPersonWithPremiumAccountAndOverdraft() {
        Account account = getAccountByTypeAndMoney(true, -10.0);
        Customer customer = getPersonCustomer(account);
        customer.withdraw(10, "EUR");
        assertEquals(-21.0, account.getMoney(), DELTA);
    }

    @Test
    void testWithdrawCompanyWithNormalAccount() {
        Account account = getAccountByTypeAndMoney(false, 34);
        Customer customer = getCompanyCustomer(account);
        customer.withdraw(10, "EUR");
        assertEquals(24.0, account.getMoney(), DELTA);
    }

    @Test
    void testWithdrawCompanyWithNormalAccountAndOverdraft() {
        Account account = getAccountByTypeAndMoney(false, -10);
        Customer customer = getCompanyCustomer(account);
        customer.withdraw(10, "EUR");
        assertEquals(-21.0, account.getMoney(), DELTA);
    }

    @Test
    void testWithdrawCompanyWithPremiumAccount() {
        Account account = getAccountByTypeAndMoney(true, 34);
        Customer customer = getCompanyCustomer(account);
        customer.withdraw(10, "EUR");
        assertEquals(24.0, account.getMoney(), DELTA);
    }

    @Test
    void testWithdrawCompanyWithPremiumAccountAndOverdraft() {
        Account account = getAccountByTypeAndMoney(true, -10);
        Customer customer = getCompanyCustomer(account);
        customer.withdraw(10, "EUR");
        assertEquals(-20.25, account.getMoney(), DELTA);
    }

    @Test
    void testPrintCustomerDaysOverdrawn() {
        Customer customer = getPersonWithAccount(false);
        assertEquals("danix dan Account: IBAN: RO023INGB434321431241, Days Overdrawn: 9", customer.printCustomerDaysOverdrawn());
    }

    @Test
    void testPrintCustomerMoney() {
        Customer customer = getPersonWithAccount(false);
        assertEquals("danix dan Account: IBAN: RO023INGB434321431241, Money: 34.0", customer.printCustomerMoney());
    }

    @Test
    void testPrintCustomerAccountNormal() {
        Customer customer = getPersonWithAccount(false);
        assertEquals("Account: IBAN: RO023INGB434321431241, Money: 34.0, Account type: normal", customer.printCustomerAccount());
    }

    @Test
    void testPrintCustomerAccountPremium() {
        Customer customer = getPersonWithAccount(true);
        assertEquals("Account: IBAN: RO023INGB434321431241, Money: 34.0, Account type: premium", customer.printCustomerAccount());
    }

    private Customer getPersonWithAccount(boolean premium) {
        AccountType accountType = new AccountType(premium);
        Account account = new Account(accountType, 9);
        Customer customer = getPersonCustomer(account);
        account.setIban("RO023INGB434321431241");
        account.setMoney(34.0);
        account.setCurrency("EUR");
        return customer;
    }

    private Account getAccountByTypeAndMoney(boolean premium, double money) {
        AccountType accountType = new AccountType(premium);
        Account account = new Account(accountType, 9);
        account.setIban("RO023INGB434321431241");
        account.setMoney(money);
        account.setCurrency("EUR");
        return account;
    }

    private Customer getPersonCustomer(Account account) {
        Customer customer = new Customer("danix", "dan", "dan@mail.com", CustomerType.PERSON, account);
        account.setCustomer(customer);
        return customer;
    }

    private Customer getCompanyCustomer(Account account) {
        Customer customer = new Customer("company", "company@mail.com", account, 0.50);
        account.setCustomer(customer);
        return customer;
    }
}
