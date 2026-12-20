package ff.shared;

import java.math.BigDecimal;

public final class Rules {
    private Rules() {
    }

    public static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }

    public static void positive(BigDecimal n) {
        require(n != null && n.signum() > 0, "Количество должно быть положительным");
    }
}
