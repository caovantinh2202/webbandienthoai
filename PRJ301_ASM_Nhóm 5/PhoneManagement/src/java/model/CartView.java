package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class CartView {

    private final List<CartItem> items = new ArrayList<>();

    public List<CartItem> getItems() {
        return items;
    }

    public BigDecimal getSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getLineTotal());
        }
        return total;
    }

    public BigDecimal getOriginalSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            total = total.add(item.getOriginalLineTotal());
        }
        return total;
    }

    public BigDecimal getPromotionSavings() {
        BigDecimal savings = getOriginalSubtotal().subtract(getSubtotal());
        return savings.signum() > 0 ? savings : BigDecimal.ZERO;
    }

    public int getTotalQuantity() {
        int total = 0;
        for (CartItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
