import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class OverdraftFeePolicyTest {

    private static final double DELTA = 1e-9;

    @Test
    void customerTypeSelectsPolicy() {
        assertInstanceOf(PersonOverdraftFeePolicy.class, CustomerType.PERSON.overdraftFeePolicy(0.5));
        assertInstanceOf(CompanyOverdraftFeePolicy.class, CustomerType.COMPANY.overdraftFeePolicy(0.5));
    }

    @ParameterizedTest(name = "{0} premium={1}: charge for 10 = {2}")
    @CsvSource({
            "PERSON,  false, 2.0",
            "PERSON,  true,  1.0",
            "COMPANY, false, 1.0",
            "COMPANY, true,  0.25"
    })
    void overdraftChargeMatchesOriginalCoefficients(CustomerType customerType, boolean premium, double charge) {
        Account account = new Account(new AccountType(premium), 9);
        assertEquals(charge, customerType.overdraftFeePolicy(0.5).overdraftCharge(10, account), DELTA);
    }

    @Test
    void personPolicyIgnoresCompanyDiscount() {
        Account account = new Account(new AccountType(false), 9);
        assertEquals(2.0, CustomerType.PERSON.overdraftFeePolicy(0.1).overdraftCharge(10, account), DELTA);
    }
}
