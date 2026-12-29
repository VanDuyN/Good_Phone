package com.example.goodphone.data.model;

import com.google.gson.TypeAdapter;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

/** The part of a discount code that can still change. A field left null takes that limit away. */
@JsonAdapter(DiscountLimits.Writer.class)
public class DiscountLimits {
    /** Only a percentage has a most that it takes off. */
    public boolean percent;
    public Long maxAmount;
    public long minSubtotal;
    public String startsOn;
    public String endsOn;
    public Integer maxUses;
    public boolean oncePerCustomer;

    /** Gson leaves nulls out by default, and the server would then keep the old limit. */
    static class Writer extends TypeAdapter<DiscountLimits> {
        @Override
        public void write(JsonWriter out, DiscountLimits limits) throws IOException {
            boolean before = out.getSerializeNulls();
            out.setSerializeNulls(true);
            out.beginObject();
            if (limits.percent) {
                out.name("maxAmount").value(limits.maxAmount);
            }
            out.name("minSubtotal").value(limits.minSubtotal);
            out.name("startsOn").value(limits.startsOn);
            out.name("endsOn").value(limits.endsOn);
            out.name("maxUses").value(limits.maxUses);
            out.name("oncePerCustomer").value(limits.oncePerCustomer);
            out.endObject();
            out.setSerializeNulls(before);
        }

        @Override
        public DiscountLimits read(JsonReader in) {
            throw new UnsupportedOperationException("Only sent, never received");
        }
    }
}
