package com.example.goodphone.domain;

import static org.junit.Assert.assertEquals;

import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.domain.ProductForm.Problem;

import org.junit.Test;

public class ProductFormTest {
    @Test
    public void reportsTheFirstFieldToCorrect() {
        assertEquals(Problem.NAME, new ProductForm(" ", "", "", "", "").check());
        assertEquals(Problem.BRAND, new ProductForm("A", " ", "", "", "").check());
        assertEquals(Problem.PRICE, new ProductForm("A", "B", "", "", "").check());
        assertEquals(Problem.STOCK, new ProductForm("A", "B", "1", "", "").check());
        assertEquals(Problem.NONE, new ProductForm("A", "B", "1", "", "0").check());
    }

    @Test
    public void keepsNumbersInsideTheServerLimits() {
        assertEquals(Problem.PRICE, new ProductForm("A", "B", "0", "", "1").check());
        assertEquals(Problem.PRICE, new ProductForm("A", "B", "1000000001", "", "1").check());
        assertEquals(Problem.PRICE,
                new ProductForm("A", "B", "99999999999999999999", "", "1").check());
        assertEquals(Problem.STOCK, new ProductForm("A", "B", "1", "", "-1").check());
        assertEquals(Problem.STOCK, new ProductForm("A", "B", "1", "", "100001").check());
    }

    @Test
    public void trimsWhatIsSent() {
        ProductInput input = new ProductForm(" A ", " B ", " 1000 ", "", " 5 ")
                .toInput(new ProductSpecs());
        assertEquals("A", input.name);
        assertEquals("B", input.brand);
        assertEquals((Long) 1000L, input.price);
        assertEquals((Integer) 5, input.stock);
    }

    @Test
    public void aSaleNeedsAHigherPriceBefore() {
        assertEquals(Problem.ORIGINAL_PRICE,
                new ProductForm("A", "B", "1000", "1000", "1").check());
        assertEquals(Problem.ORIGINAL_PRICE,
                new ProductForm("A", "B", "1000", "1000000001", "1").check());
        ProductForm sale = new ProductForm("A", "B", "1000", " 1200 ", "1");
        assertEquals(Problem.NONE, sale.check());
        assertEquals((Long) 1200L, sale.toInput(new ProductSpecs()).originalPrice);
    }
}
