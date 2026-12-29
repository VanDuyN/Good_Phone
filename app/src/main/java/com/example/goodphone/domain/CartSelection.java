package com.example.goodphone.domain;

import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.CartLine;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Which cart lines are ticked. Keyed by product id, so it survives lines being removed. */
public final class CartSelection {
    private final Set<String> selected = new LinkedHashSet<>();

    public boolean contains(String productId) {
        return selected.contains(productId);
    }

    public void set(String productId, boolean ticked) {
        if (ticked) {
            selected.add(productId);
        } else {
            selected.remove(productId);
        }
    }

    /** Ticks or clears every line that can be ordered. */
    public void setAll(Cart cart, boolean ticked) {
        selected.clear();
        if (ticked) {
            for (CartLine line : cart.items) {
                if (line.available) {
                    selected.add(line.product.id);
                }
            }
        }
    }

    /** Forgets lines that have left the cart or can no longer be ordered. */
    public void retainOrderable(Cart cart) {
        Set<String> orderable = new LinkedHashSet<>();
        for (CartLine line : cart.items) {
            if (line.available) {
                orderable.add(line.product.id);
            }
        }
        selected.retainAll(orderable);
    }

    public boolean isEmpty() {
        return selected.isEmpty();
    }

    public boolean isAll(Cart cart) {
        int orderable = 0;
        for (CartLine line : cart.items) {
            if (line.available) {
                orderable++;
            }
        }
        return orderable > 0 && selected.size() == orderable;
    }

    /** Sum of the ticked lines, from the line totals the server computed. */
    public long total(Cart cart) {
        long total = 0;
        for (CartLine line : cart.items) {
            if (selected.contains(line.product.id)) {
                total += line.lineTotal;
            }
        }
        return total;
    }

    public List<String> productIds() {
        return new ArrayList<>(selected);
    }
}
