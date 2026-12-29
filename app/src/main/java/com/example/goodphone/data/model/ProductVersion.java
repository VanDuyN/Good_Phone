package com.example.goodphone.data.model;

/** One version of a phone, such as the 256 GB one. Each version is a product of its own. */
public class ProductVersion {
    /** The id of the product to open and to put in the cart. */
    public String id;
    public String versionName;
    public long price;
    public int stock;
    public String imageUrl;
}
