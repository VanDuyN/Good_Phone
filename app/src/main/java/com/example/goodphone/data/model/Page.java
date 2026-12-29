package com.example.goodphone.data.model;

import java.util.List;

/** One page of a list route. */
public class Page<T> {
    public List<T> items;
    public Pagination pagination;

    public boolean hasNext() {
        return pagination != null && pagination.page < pagination.totalPages;
    }

    public static class Pagination {
        public int page;
        public int limit;
        public int total;
        public int totalPages;
    }
}
