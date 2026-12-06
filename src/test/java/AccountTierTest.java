import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountTierTest {

    private static final double DELTA = 1e-9;

    @ParameterizedTest(name = "premium={0} -> {1}")
    @CsvSource({
            "false, NORMAL, normal",
            "true,  PREMIUM, premium"
    })
    void legacyBooleanConstructorMapsToTier(boolean premium, AccountTier tier, String text) {
        AccountType type = new AccountType(premium);
        assertEquals(tier, type.getTier());
        assertEquals(premium, type.isPremium());
        assertEquals(text, type.toString());
    }

    @Test
    void tierConstructorKeepsAccountRules() {
        Account premium = new Account(new AccountType(AccountTier.PREMIUM), 9);
        Account normal = new Account(new AccountType(AccountTier.NORMAL), 9);
        assertEquals(16.5, premium.bankcharge(), DELTA);
        assertEquals(0.10, premium.overdraftFee(), DELTA);
        assertEquals(0.20, normal.overdraftFee(), DELTA);
    }

    @Test
    void tierKnowsWhetherItIsPremium() {
        assertTrue(AccountTier.PREMIUM.isPremium());
        assertFalse(AccountTier.NORMAL.isPremium());
    }
}
