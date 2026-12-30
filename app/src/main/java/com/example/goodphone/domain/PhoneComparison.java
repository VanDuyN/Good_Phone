package com.example.goodphone.domain;

import androidx.annotation.NonNull;

import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductSpecs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** The specification sheets of two phones, line by line. */
public final class PhoneComparison {
    /** The lines of a specification sheet, in the order they are shown. */
    public enum Field {
        SCREEN_SIZE,
        SCREEN_TECHNOLOGY,
        SCREEN_FEATURE,
        REAR_CAMERA,
        REAR_VIDEO,
        FRONT_CAMERA,
        FRONT_VIDEO,
        CHIPSET,
        RAM,
        ROM,
        BATTERY,
        CHARGER,
        OPERATING_SYSTEM,
        NETWORK,
        WIFI,
        BLUETOOTH,
        GPS,
        WATERPROOF,
        AUDIO
    }

    /** One line. A value the shop did not fill in is empty. */
    public static final class Row {
        @NonNull
        public final Field field;
        @NonNull
        public final String first;
        @NonNull
        public final String second;
        /** Also true when only one phone has a value: the shop may know more about that one. */
        public final boolean isDifferent;

        private Row(Field field, String first, String second) {
            this.field = field;
            this.first = first == null ? "" : first.trim();
            this.second = second == null ? "" : second.trim();
            isDifferent = !plain(this.first).equals(plain(this.second));
        }

        private boolean isEmpty() {
            return first.isEmpty() && second.isEmpty();
        }

        /** Staff type the sheets by hand: "8 GB" and "8  gb" are the same. */
        private static String plain(String value) {
            return value.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        }
    }

    @NonNull
    public final Product first;
    @NonNull
    public final Product second;
    /** Without the lines that are empty for both. */
    @NonNull
    public final List<Row> rows;

    public PhoneComparison(@NonNull Product first, @NonNull Product second) {
        this.first = first;
        this.second = second;
        ProductSpecs one = first.specs == null ? new ProductSpecs() : first.specs;
        ProductSpecs other = second.specs == null ? new ProductSpecs() : second.specs;
        List<Row> filled = new ArrayList<>();
        for (Field field : Field.values()) {
            Row row = new Row(field, value(one, field), value(other, field));
            if (!row.isEmpty()) {
                filled.add(row);
            }
        }
        rows = Collections.unmodifiableList(filled);
    }

    @NonNull
    public List<Row> differences() {
        List<Row> different = new ArrayList<>();
        for (Row row : rows) {
            if (row.isDifferent) {
                different.add(row);
            }
        }
        return different;
    }

    private static String value(ProductSpecs specs, Field field) {
        switch (field) {
            case SCREEN_SIZE:
                return specs.screenSize;
            case SCREEN_TECHNOLOGY:
                return specs.screenTechnology;
            case SCREEN_FEATURE:
                return specs.screenFeature;
            case REAR_CAMERA:
                return specs.rearCamera;
            case REAR_VIDEO:
                return specs.rearVideo;
            case FRONT_CAMERA:
                return specs.frontCamera;
            case FRONT_VIDEO:
                return specs.frontVideo;
            case CHIPSET:
                return specs.chipset;
            case RAM:
                return specs.ram;
            case ROM:
                return specs.rom;
            case BATTERY:
                return specs.battery;
            case CHARGER:
                return specs.charger;
            case OPERATING_SYSTEM:
                return specs.operatingSystem;
            case NETWORK:
                return specs.network;
            case WIFI:
                return specs.wifi;
            case BLUETOOTH:
                return specs.bluetooth;
            case GPS:
                return specs.gps;
            case WATERPROOF:
                return specs.waterproof;
            case AUDIO:
                return specs.audio;
            default:
                throw new IllegalArgumentException(field.name());
        }
    }
}
