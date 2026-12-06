import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AccountBankchargeCharacterizationTest {

    private static final double DELTA = 1e-9;

    @ParameterizedTest(name = "premium={0}, daysOverdrawn={1}: bankcharge = {2}")
    @CsvSource({
            "false, 0,  4.5",
            "false, 9,  20.25",
            "true,  7,  14.5",
            "true,  8,  15.5"
    })
    void bankchargeCoversNormalAndPremiumBranches(boolean premium, int daysOverdrawn, double charge) {
        Account account = new Account(new AccountType(premium), daysOverdrawn);
        assertEquals(charge, account.bankcharge(), DELTA);
    }
}
