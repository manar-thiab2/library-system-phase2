package strategy;

public class JournalFineStrategy implements FineStrategy {
    private static final double DAILY_FINE = 15.0;

    @Override
    public double calculateFine(int overdueDays) {
        return overdueDays * DAILY_FINE;
    }
}