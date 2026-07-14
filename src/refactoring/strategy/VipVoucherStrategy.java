package refactoring.strategy;

public class VipVoucherStrategy implements VoucherStrategy {
    @Override
    public double applyVoucher(double total) {
        return total * 0.8;
    }
}
