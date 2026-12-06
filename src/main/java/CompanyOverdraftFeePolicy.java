final class CompanyOverdraftFeePolicy implements OverdraftFeePolicy {

    private final double companyOverdraftDiscount;

    CompanyOverdraftFeePolicy(double companyOverdraftDiscount) {
        this.companyOverdraftDiscount = companyOverdraftDiscount;
    }

    @Override
    public double overdraftCharge(double sum, Account account) {
        if (account.getType().isPremium()) {
            return sum * account.overdraftFee() * companyOverdraftDiscount / 2;
        }
        return sum * account.overdraftFee() * companyOverdraftDiscount;
    }
}
