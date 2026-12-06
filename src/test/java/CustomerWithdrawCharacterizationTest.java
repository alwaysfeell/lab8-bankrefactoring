import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerWithdrawCharacterizationTest {

    private static final double DELTA = 1e-9;

    @ParameterizedTest(name = "{0} {1}: {2} - 10 EUR = {3}")
    @CsvSource({
            "PERSON,  normal,  34.0,  24.0",
            "PERSON,  normal,  -10.0, -22.0",
            "PERSON,  premium, 34.0,  24.0",
            "PERSON,  premium, -10.0, -21.0",
            "COMPANY, normal,  34.0,  24.0",
            "COMPANY, normal,  -10.0, -21.0",
            "COMPANY, premium, 34.0,  24.0",
            "COMPANY, premium, -10.0, -20.25"
    })
    void withdrawTenEuroFollowsFeeMatrix(CustomerType customerType, String accountType, double before, double after) {
        Account account = account(accountType, before);
        customer(customerType, account).withdraw(10, "EUR");
        assertEquals(after, account.getMoney(), DELTA);
    }

    @ParameterizedTest(name = "{0} {1}: wrong currency keeps balance {2}")
    @CsvSource({
            "PERSON,  normal,  34.0",
            "PERSON,  premium, -10.0",
            "COMPANY, normal,  -10.0",
            "COMPANY, premium, 34.0"
    })
    void wrongCurrencyThrowsAndKeepsBalance(CustomerType customerType, String accountType, double before) {
        Account account = account(accountType, before);
        Customer customer = customer(customerType, account);
        RuntimeException exception = assertThrows(RuntimeException.class, () -> customer.withdraw(10, "USD"));
        assertEquals(RuntimeException.class, exception.getClass());
        assertEquals("Can't extract withdraw USD", exception.getMessage());
        assertEquals(before, account.getMoney(), DELTA);
    }

    @ParameterizedTest(name = "{0} {1}: zero balance is not overdraft")
    @CsvSource({
            "PERSON,  normal",
            "PERSON,  premium",
            "COMPANY, normal",
            "COMPANY, premium"
    })
    void zeroBalanceUsesNotOverdraftBranch(CustomerType customerType, String accountType) {
        Account account = account(accountType, 0.0);
        customer(customerType, account).withdraw(10, "EUR");
        assertEquals(-10.0, account.getMoney(), DELTA);
    }

    @ParameterizedTest(name = "{0} {1}: positive balance crosses zero without fee")
    @CsvSource({
            "PERSON,  normal",
            "PERSON,  premium",
            "COMPANY, normal",
            "COMPANY, premium"
    })
    void positiveBalanceCrossingZeroHasNoFee(CustomerType customerType, String accountType) {
        Account account = account(accountType, 5.0);
        customer(customerType, account).withdraw(10, "EUR");
        assertEquals(-5.0, account.getMoney(), DELTA);
    }

    @ParameterizedTest(name = "{0} {1}: {2} - {3} EUR = {4}")
    @CsvSource({
            "PERSON,  normal,  34.0,  0,   34.0",
            "PERSON,  normal,  -10.0, 0,   -10.0",
            "COMPANY, premium, -10.0, 0,   -10.0",
            "PERSON,  normal,  34.0,  -10, 44.0",
            "PERSON,  normal,  -10.0, -10, 2.0",
            "PERSON,  premium, -10.0, -10, 1.0",
            "COMPANY, normal,  -10.0, -10, 1.0",
            "COMPANY, premium, -10.0, -10, 0.25"
    })
    void zeroAndNegativeSumsAreCharacterizedWithoutNewRules(CustomerType customerType, String accountType,
                                                            double before, double sum, double after) {
        Account account = account(accountType, before);
        customer(customerType, account).withdraw(sum, "EUR");
        assertEquals(after, account.getMoney(), DELTA);
    }

    @Test
    void companyDiscountIsAppliedOnlyToFeePart() {
        Account account = account("premium", -10.0);
        new Customer("company", "company@mail.com", account, 0.25).withdraw(10, "EUR");
        assertEquals(-20.125, account.getMoney(), DELTA);
    }

    @Test
    void nullCustomerTypeFailsEvenWithoutOverdraft() {
        Account account = account("normal", 34.0);
        Customer customer = new Customer("danix", "dan", "dan@mail.com", null, account);
        assertThrows(NullPointerException.class, () -> customer.withdraw(10, "EUR"));
        assertEquals(34.0, account.getMoney(), DELTA);
    }

    private Account account(String accountType, double money) {
        Account account = new Account(new AccountType("premium".equals(accountType)), 9);
        account.setIban("RO023INGB434321431241");
        account.setMoney(money);
        account.setCurrency("EUR");
        return account;
    }

    private Customer customer(CustomerType customerType, Account account) {
        Customer customer = customerType == CustomerType.COMPANY
                ? new Customer("company", "company@mail.com", account, 0.50)
                : new Customer("danix", "dan", "dan@mail.com", CustomerType.PERSON, account);
        account.setCustomer(customer);
        return customer;
    }
}
