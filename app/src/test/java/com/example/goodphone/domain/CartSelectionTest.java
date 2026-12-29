package com.example.goodphone.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.data.model.ProductSummary;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class CartSelectionTest {
    private final CartSelection selection = new CartSelection();

    private static CartLine line(String id, long lineTotal, boolean available) {
        CartLine line = new CartLine();
        line.product = new ProductSummary();
        line.product.id = id;
        line.quantity = 1;
        line.lineTotal = lineTotal;
        line.available = available;
        return line;
    }

    private static Cart cart(CartLine... lines) {
        Cart cart = new Cart();
        cart.items = Arrays.asList(lines);
        return cart;
    }

    @Test
    public void totalCoversOnlyTickedLines() {
        Cart cart = cart(line("a", 3_000_000_000L, true), line("b", 5, true), line("c", 7, true));
        selection.set("a", true);
        selection.set("c", true);
        assertEquals(3_000_000_007L, selection.total(cart));
        selection.set("a", false);
        assertEquals(7, selection.total(cart));
    }

    @Test
    public void selectAllSkipsLinesThatCannotBeOrdered() {
        Cart cart = cart(line("a", 1, true), line("b", 2, false));
        selection.setAll(cart, true);
        assertEquals(Collections.singletonList("a"), selection.productIds());
        assertTrue(selection.isAll(cart));
        selection.setAll(cart, false);
        assertTrue(selection.isEmpty());
    }

    @Test
    public void removedLinesLeaveTheSelection() {
        Cart before = cart(line("a", 1, true), line("b", 2, true));
        selection.setAll(before, true);
        Cart after = cart(line("b", 2, true));
        selection.retainOrderable(after);
        assertEquals(Collections.singletonList("b"), selection.productIds());
        assertEquals(2, selection.total(after));
    }

    @Test
    public void emptyCartIsNeverFullySelected() {
        assertFalse(selection.isAll(cart()));
    }
}
