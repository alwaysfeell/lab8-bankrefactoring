interface OverdraftFeePolicy {

    double overdraftCharge(double sum, Account account);
}
