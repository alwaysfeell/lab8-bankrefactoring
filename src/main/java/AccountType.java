public class AccountType {
    private final AccountTier tier;

    AccountType(boolean premium) {
        this(premium ? AccountTier.PREMIUM : AccountTier.NORMAL);
    }

    AccountType(AccountTier tier) {
        this.tier = tier;
    }

    public AccountTier getTier() {
        return tier;
    }

    public boolean isPremium() {
        return tier.isPremium();
    }

    @Override
    public String toString() {
        return tier.toString();
    }
}
