package refactoring.strategy;

public class FreeShipVoucherStrategy implements VoucherStrategy {
    @Override
    public double applyVoucher(double total) {
        return total - 30000;
    }
}
