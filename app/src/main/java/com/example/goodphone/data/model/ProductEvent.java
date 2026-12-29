package com.example.goodphone.data.model;

import java.util.List;

/** Something staff did to a product: added it, changed it or deleted it. */
public class ProductEvent {
    public static final String CREATED = "created";
    public static final String DELETED = "deleted";

    public String at;
    public String action;
    /** Null when that account is gone. */
    public String name;
    /** Empty unless the product was changed. */
    public List<Change> changes;

    public static class Change {
        /** The name of the field in the API; a specification is called specs.ram and so on. */
        public String field;
        /** Text, a number, true or false, or null when the field was empty. */
        public Object from;
        public Object to;
    }
}
