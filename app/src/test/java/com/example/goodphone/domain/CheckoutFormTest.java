package com.example.goodphone.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.goodphone.data.model.OrderRequest;
import com.example.goodphone.domain.CheckoutForm.Problem;

import org.junit.Test;

public class CheckoutFormTest {
    @Test
    public void reportsTheFirstFieldToCorrect() {
        assertEquals(Problem.NAME, form(" ", "x", "", "", "", "").check());
        assertEquals(Problem.PHONE, form("An", "12", "", "", "", "").check());
        assertEquals(Problem.DISTRICT, form("An", "0900000000", " ", "", "", "").check());
        assertEquals(Problem.WARD, form("An", "0900000000", "D", "", "", "").check());
        assertEquals(Problem.STREET, form("An", "0900000000", "D", "W", "", "").check());
        assertEquals(Problem.NONE, form("An", "0900000000", "D", "W", "S", "").check());
    }

    @Test
    public void limitsTheNote() {
        String longest = new String(new char[CheckoutForm.NOTE_MAX]).replace('\0', 'a');
        assertEquals(Problem.NONE, form("An", "0900000000", "D", "W", "S", longest).check());
        assertEquals(Problem.NOTE,
                form("An", "0900000000", "D", "W", "S", longest + "a").check());
    }

    @Test
    public void trimsAndLeavesAnEmptyNoteOut() {
        OrderRequest order = form(" An ", " 0900000000 ", "D", "W", " S ", "  ")
                .toOrder(OrderRequest.buyNow("p1", 2), 5L, false);
        assertEquals("An", order.recipientName);
        assertEquals("0900000000", order.phone);
        assertEquals("S", order.shippingAddress.street);
        assertEquals("cod", order.paymentMethod);
        assertNull(order.note);
        assertNull(order.saveAddress);
    }

    private static CheckoutForm form(String name, String phone, String district, String ward,
                                     String street, String note) {
        return new CheckoutForm(name, phone, district, ward, street, note);
    }
}
