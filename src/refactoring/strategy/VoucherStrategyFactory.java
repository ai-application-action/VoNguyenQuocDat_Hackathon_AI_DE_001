package refactoring.strategy;

import java.util.LinkedHashMap;
import java.util.Map;

public class VoucherStrategyFactory {
    private static final Map<String, VoucherStrategy> registry = new LinkedHashMap<>();

    static {
        // Register default strategies
        registry.put("VIP", new VipVoucherStrategy());
        registry.put("FREESHIP", new FreeShipVoucherStrategy());
    }

    public static VoucherStrategy getVoucherStrategy(String voucherCode) {
        if (voucherCode == null || voucherCode.trim().isEmpty()) {
            return new NoVoucherStrategy();
        }
        
        for (Map.Entry<String, VoucherStrategy> entry : registry.entrySet()) {
            if (voucherCode.toUpperCase().startsWith(entry.getKey().toUpperCase())) {
                return entry.getValue();
            }
        }
        
        return new NoVoucherStrategy();
    }

    /**
     * Registers a new voucher prefix and its strategy.
     * Keeps the factory OCP-compliant.
     */
    public static void register(String prefix, VoucherStrategy strategy) {
        registry.put(prefix, strategy);
    }
}
