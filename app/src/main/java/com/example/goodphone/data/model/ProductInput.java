package com.example.goodphone.data.model;

import com.google.gson.annotations.JsonAdapter;

/** Body of the admin create and edit routes. A field left null is not sent, except where noted. */
public class ProductInput {
    public String name;
    public String brand;
    public Long price;
    /** Always sent, because null is what ends a sale. */
    @JsonAdapter(value = NullIsSent.class, nullSafe = false)
    public Long originalPrice;
    /** Always sent with the version name, because two nulls take the product out of its model. */
    @JsonAdapter(value = NullIsSent.class, nullSafe = false)
    public String model;
    @JsonAdapter(value = NullIsSent.class, nullSafe = false)
    public String versionName;
    public Integer stock;
    /** On an edit: the stock the screen loaded, so that sales made since are not undone. */
    public Integer expectedStock;
    /** True keeps the product from customers. */
    public Boolean isHidden;
    public ProductSpecs specs;
}
