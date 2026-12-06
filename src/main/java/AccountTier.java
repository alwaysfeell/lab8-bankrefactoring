import java.util.Locale;

public enum AccountTier {
    NORMAL,
    PREMIUM;

    public boolean isPremium() {
        return this == PREMIUM;
    }

    @Override
    public String toString() {
        return name().toLowerCase(Locale.ROOT);
    }
}
