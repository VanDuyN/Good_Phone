package com.example.goodphone.data.model;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;

/** Full product, including the specification sheet. */
public class Product extends ProductSummary {
    public ProductSpecs specs;
    /** What the versions of one phone have in common, or null when it is not grouped. */
    public String model;
    /** What sets this version apart, such as "256 GB". Null together with the model. */
    public String versionName;
    /** Every version including this one, the cheapest first. */
    public List<ProductVersion> versions;
    /** Oldest first, without the main photo. Null from a server that does not know them yet. */
    public List<Photo> photos;
    public String createdAt;
    public String updatedAt;

    /** True when there is something to choose between. */
    public boolean hasOtherVersions() {
        return versions != null && versions.size() > 1;
    }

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
