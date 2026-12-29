package com.example.goodphone.data.model;

import java.util.List;

/** Everything the home screen shows, from a single request. */
public class HomeSections {
    public List<Section> sections;

    public static class Section {
        /** Brand to pass to the product list, or "all". */
        public String key;
        public List<ProductSummary> items;
    }
}
