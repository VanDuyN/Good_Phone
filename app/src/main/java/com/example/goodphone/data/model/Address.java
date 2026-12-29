package com.example.goodphone.data.model;

/** Delivery address. Fields left null are not sent. */
public class Address {
    public String id;
    public String label;
    public String street;
    public String ward;
    public String district;
    public String city;
    public Boolean isDefault;

    public static Address of(String street, String ward, String district) {
        Address address = new Address();
        address.street = street;
        address.ward = ward;
        address.district = district;
        return address;
    }

    public String singleLine() {
        StringBuilder line = new StringBuilder();
        for (String part : new String[]{street, ward, district, city}) {
            if (part != null && !part.trim().isEmpty()) {
                if (line.length() > 0) {
                    line.append(", ");
                }
                line.append(part.trim());
            }
        }
        return line.toString();
    }
}
