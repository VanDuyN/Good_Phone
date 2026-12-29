package com.example.goodphone.data.model;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

/** Full product, including the specification sheet. */
public class Product extends ProductSummary {
    public ProductSpecs specs;
    /** Oldest first, without the main photo. Null from a server that does not know them yet. */
    public List<Photo> photos;
    public String createdAt;
    public String updatedAt;

    /** Paths of every photo, the main one first. Empty when there is none. */
    @NonNull
    public List<String> allPhotos() {
        List<String> all = new ArrayList<>();
        if (imageUrl != null) {
            all.add(imageUrl);
        }
        if (photos != null) {
            for (Photo photo : photos) {
                all.add(photo.url);
            }
        }
        return all;
    }
}
