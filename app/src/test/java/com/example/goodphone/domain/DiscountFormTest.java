package com.example.goodphone.domain;

import static com.example.goodphone.domain.DiscountForm.Problem;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.goodphone.data.model.DiscountInput;

import org.junit.Before;
import org.junit.Test;

public class DiscountFormTest {
    private final DiscountForm form = new DiscountForm();

    @Before
    public void setUp() {
        form.code = " TET-2027 ";
        form.percent = true;
        form.value = "10";
    }

    @Test
    public void onlyTheCodeAndTheValueAreNeeded() {
        assertEquals(Problem.NONE, form.check());
        DiscountInput input = form.toInput();
        assertEquals("TET-2027", input.code);
        assertEquals("percent", input.kind);
        assertEquals((Long) 10L, input.value);
        assertNull(input.maxAmount);
        assertNull(input.minSubtotal);
        assertNull(input.startsOn);
        assertNull(input.maxUses);
    }

    @Test
    public void theCodeIsShortAndPlain() {
        for (String wrong : new String[]{"", "AB", "GIẢM10", "A B C", "A23456789012345678901"}) {
            form.code = wrong;
            assertEquals(wrong, Problem.CODE, form.check());
        }
    }

    @Test
    public void aPercentageEndsAtAHundredButAnAmountDoesNot() {
        form.value = "101";
        assertEquals(Problem.VALUE, form.check());
        form.percent = false;
        assertEquals(Problem.NONE, form.check());
        form.value = "";
        assertEquals(Problem.VALUE, form.check());
    }

    @Test
    public void anAmountHasNoMaximumOfItsOwn() {
        form.maxAmount = "0";
        assertEquals(Problem.MAX_AMOUNT, form.check());
        form.percent = false;
        assertEquals(Problem.NONE, form.check());
        form.maxAmount = "5000";
        assertNull(form.toInput().maxAmount);
    }

    @Test
    public void daysMustExistAndFollowEachOther() {
        form.startsOn = "30/02/2027";
        assertEquals(Problem.START, form.check());
        form.startsOn = "20/1/2027";
        form.endsOn = "19/01/2027";
        assertEquals(Problem.END, form.check());
        form.endsOn = "20/01/27";
        assertEquals(Problem.END, form.check());
        form.endsOn = "20/01/2027";
        assertEquals(Problem.NONE, form.check());
        assertEquals("2027-01-20", form.toInput().startsOn);
        assertEquals("2027-01-20", form.toInput().endsOn);
    }

    @Test
    public void theOtherLimitsAreNumbersInRange() {
        form.minSubtotal = "-1";
        assertEquals(Problem.MIN_SUBTOTAL, form.check());
        form.minSubtotal = "3000000";
        form.maxUses = "0";
        assertEquals(Problem.USES, form.check());
        form.maxUses = "100";
        assertEquals(Problem.NONE, form.check());
        assertEquals((Integer) 100, form.toInput().maxUses);
    }
}
