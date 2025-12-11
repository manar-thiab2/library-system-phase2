package strategy;
public class CDFineStrategy implements FineStrategy {
    private static final double DAILY_FINE = 20.0;

    @Override
    public double calculateFine(int overdueDays) {
        return overdueDays * DAILY_FINE;
    }
}