package refactoring.strategy;

public class NoVoucherStrategy implements VoucherStrategy {
    @Override
    public double applyVoucher(double total) {
        return total;
    }
}
