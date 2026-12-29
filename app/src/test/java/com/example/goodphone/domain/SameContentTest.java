package com.example.goodphone.domain;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.data.model.ProductSummary;

import org.junit.Test;

/** Lists redraw a row only when these say it changed. */
public class SameContentTest {
    @Test
    public void anotherQuantityRedrawsTheLine() {
        assertTrue(line(1, 5).hasSameContent(line(1, 5)));
        assertFalse(line(1, 5).hasSameContent(line(2, 5)));
    }

    @Test
    public void stockLeftIsShownInTheCartSoItRedrawsTheLine() {
        assertFalse(line(1, 5).hasSameContent(line(1, 4)));
    }

    @Test
    public void aMissingPictureIsNotAnError() {
        ProductSummary with = line(1, 5).product;
        with.imageUrl = "/uploads/a.jpg";
        assertFalse(line(1, 5).product.hasSameContent(with));
    }

    private static CartLine line(int quantity, int stock) {
        CartLine line = new CartLine();
        line.quantity = quantity;
        line.product = new ProductSummary();
        line.product.name = "Phone";
        line.product.stock = stock;
        return line;
    }
}
