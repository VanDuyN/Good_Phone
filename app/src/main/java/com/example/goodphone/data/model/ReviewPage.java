package com.example.goodphone.data.model;

import java.util.Map;

/** Some reviews of a product, and how many customers gave each number of stars. */
public class ReviewPage extends Page<Review> {
    /** By stars, 1 to 5. Counts all reviews, whichever the page was filtered to. */
    public Map<Integer, Integer> ratingCounts;

    public int count(int stars) {
        Integer count = ratingCounts == null ? null : ratingCounts.get(stars);
        return count == null ? 0 : count;
    }

    public int countAll() {
        int all = 0;
        for (int stars = 1; stars <= 5; stars++) {
            all += count(stars);
        }
        return all;
    }
}
