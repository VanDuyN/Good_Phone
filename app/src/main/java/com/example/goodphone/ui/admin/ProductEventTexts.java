package com.example.goodphone.ui.admin;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductEvent;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Puts an entry of a product's history into words. */
final class ProductEventTexts {
    private static final Map<String, Integer> FIELDS = new HashMap<>();

    static {
        FIELDS.put("name", R.string.product_name);
        FIELDS.put("brand", R.string.product_brand);
        FIELDS.put("price", R.string.product_price);
        FIELDS.put("originalPrice", R.string.history_original_price);
        FIELDS.put("stock", R.string.product_stock);
        FIELDS.put("isHidden", R.string.history_hidden);
        FIELDS.put("model", R.string.history_model);
        FIELDS.put("versionName", R.string.product_version);
        FIELDS.put("imageUrl", R.string.product_image);
        FIELDS.put("specs.screenSize", R.string.specs_screen_size);
        FIELDS.put("specs.screenTechnology", R.string.specs_screen_technology);
        FIELDS.put("specs.screenFeature", R.string.specs_screen_feature);
        FIELDS.put("specs.rearCamera", R.string.specs_rear_camera);
        FIELDS.put("specs.rearVideo", R.string.specs_rear_video);
        FIELDS.put("specs.frontCamera", R.string.specs_front_camera);
        FIELDS.put("specs.frontVideo", R.string.specs_front_video);
        FIELDS.put("specs.chipset", R.string.specs_chipset);
        FIELDS.put("specs.ram", R.string.specs_ram);
        FIELDS.put("specs.rom", R.string.specs_rom);
        FIELDS.put("specs.battery", R.string.specs_battery);
        FIELDS.put("specs.charger", R.string.specs_charger);
        FIELDS.put("specs.operatingSystem", R.string.specs_operating_system);
        FIELDS.put("specs.network", R.string.specs_network);
        FIELDS.put("specs.wifi", R.string.specs_wifi);
        FIELDS.put("specs.bluetooth", R.string.specs_bluetooth);
        FIELDS.put("specs.gps", R.string.specs_gps);
        FIELDS.put("specs.waterproof", R.string.specs_waterproof);
        FIELDS.put("specs.audio", R.string.specs_audio);
    }

    private ProductEventTexts() {
    }

    /** When, and by whom if that account still exists. */
    @NonNull
    static String moment(@NonNull Context context, @NonNull ProductEvent event) {
        String at = Timestamps.format(event.at);
        return event.name == null ? at
                : context.getString(R.string.order_history_by, at, event.name);
    }

    /** What was done, one line per field that changed. */
    @NonNull
    static String what(@NonNull Context context, @NonNull ProductEvent event) {
        if (ProductEvent.CREATED.equals(event.action)) {
            return context.getString(R.string.history_created);
        }
        if (ProductEvent.DELETED.equals(event.action)) {
            return context.getString(R.string.history_deleted);
        }
        List<String> lines = new ArrayList<>();
        if (event.changes != null) {
            for (ProductEvent.Change change : event.changes) {
                lines.add(line(context, change));
            }
        }
        return lines.isEmpty() ? context.getString(R.string.history_changed)
                : TextUtils.join("\n", lines);
    }

    private static String line(Context context, ProductEvent.Change change) {
        Integer known = FIELDS.get(change.field);
        // The form breaks some labels over two lines.
        String field = known == null ? change.field
                : context.getString(known).replace('\n', ' ');
        return "imageUrl".equals(change.field)
                ? context.getString(R.string.history_replaced, field)
                : context.getString(R.string.history_change, field,
                        value(context, change.field, change.from),
                        value(context, change.field, change.to));
    }

    private static String value(Context context, String field, Object value) {
        if (value == null || "".equals(value)) {
            return context.getString(R.string.history_empty);
        }
        if (value instanceof Boolean) {
            return context.getString((Boolean) value ? R.string.history_yes : R.string.history_no);
        }
        if (value instanceof Number) {
            long number = ((Number) value).longValue();
            return "stock".equals(field) ? String.valueOf(number) : Money.format(number);
        }
        return value.toString();
    }
}
