public enum CustomerType {
    COMPANY {
        @Override
        OverdraftFeePolicy overdraftFeePolicy(double companyOverdraftDiscount) {
            return new CompanyOverdraftFeePolicy(companyOverdraftDiscount);
        }
    },
    PERSON {
        @Override
        OverdraftFeePolicy overdraftFeePolicy(double companyOverdraftDiscount) {
            return new PersonOverdraftFeePolicy();
        }
    };

    abstract OverdraftFeePolicy overdraftFeePolicy(double companyOverdraftDiscount);
}
