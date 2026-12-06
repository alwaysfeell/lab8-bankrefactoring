final class PersonOverdraftFeePolicy implements OverdraftFeePolicy {

    @Override
    public double overdraftCharge(double sum, Account account) {
        return sum * account.overdraftFee();
    }
}
