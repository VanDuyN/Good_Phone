package com.example.goodphone.domain;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Delivery;
import com.example.goodphone.data.model.OrderRequest;

/** What the customer typed on the payment screen. */
public final class CheckoutForm {
    public static final int NOTE_MAX = 500;

    public enum Problem { NONE, NAME, PHONE, DISTRICT, WARD, STREET, NOTE }

    public final String name;
    public final String phone;
    public final String district;
    public final String ward;
    public final String street;
    public final String note;

    public CheckoutForm(@NonNull String name, @NonNull String phone, @NonNull String district,
                        @NonNull String ward, @NonNull String street, @NonNull String note) {
        this.name = name.trim();
        this.phone = phone.trim();
        this.district = district.trim();
        this.ward = ward.trim();
        this.street = street.trim();
        this.note = note.trim();
    }

    /** The first field to correct, from the top of the screen down. */
    @NonNull
    public Problem check() {
        if (!Validators.isRecipient(name)) {
            return Problem.NAME;
        }
        if (!Validators.isPhone(phone)) {
            return Problem.PHONE;
        }
        if (!Validators.isAddressPart(district)) {
            return Problem.DISTRICT;
        }
        if (!Validators.isAddressPart(ward)) {
            return Problem.WARD;
        }
        if (!Validators.isAddressPart(street)) {
            return Problem.STREET;
        }
        return note.length() > NOTE_MAX ? Problem.NOTE : Problem.NONE;
    }

    /** Completes a selection of products into an order. */
    @NonNull
    public OrderRequest toOrder(@NonNull OrderRequest selection, long expectedTotal,
                                boolean saveAddress) {
        OrderRequest order = selection.selectionOnly();
        order.recipientName = name;
        order.phone = phone;
        order.shippingAddress = Address.of(street, ward, district);
        order.note = note.isEmpty() ? null : note;
        order.paymentMethod = "cod";
        order.saveAddress = saveAddress ? true : null;
        order.expectedTotal = expectedTotal;
        return order;
    }

    /** Corrects an order that was placed before. The city is not on the form, so it stays. */
    @NonNull
    public Delivery toDelivery(@Nullable String city) {
        Delivery delivery = new Delivery();
        delivery.recipientName = name;
        delivery.phone = phone;
        delivery.shippingAddress = Address.of(street, ward, district);
        delivery.shippingAddress.city = city;
        delivery.note = note;
        return delivery;
    }
}
