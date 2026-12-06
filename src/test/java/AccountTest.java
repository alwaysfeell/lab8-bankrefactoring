import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountTest {

    private static final double DELTA = 1e-9;

    @Test
    void testBankchargePremiumLessThanAWeek() {
        Account account = getPremiumAccount(5);
        assertEquals(14.5, account.bankcharge(), DELTA);
    }

    @Test
    void testBankchargePremiumMoreThanAWeek() {
        Account account = getPremiumAccount(9);
        assertEquals(16.5, account.bankcharge(), DELTA);
    }

    @Test
    void testOverdraftFeePremium() {
        Account account = getPremiumAccount(9);
        assertEquals(0.10, account.overdraftFee(), DELTA);
    }

    @Test
    void testOverdraftFeeNotPremium() {
        Account account = getNormalAccount();
        assertEquals(0.20, account.overdraftFee(), DELTA);
    }

    @Test
    void testPrintCustomer() {
        Account account = getNormalAccount();
        Customer customer = new Customer("xxx", "xxx", "xxx@mail.com", CustomerType.PERSON, account);
        account.setCustomer(customer);
        assertEquals("xxx xxx@mail.com", account.printCustomer());
    }

    private Account getNormalAccount() {
        AccountType premium = new AccountType(false);
        return new Account(premium, 9);
    }

    private Account getPremiumAccount(int daysOverdrawn) {
        AccountType normal = new AccountType(true);
        return new Account(normal, daysOverdrawn);
    }
}
