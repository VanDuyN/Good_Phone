package com.example.goodphone.data.model;

import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

/** Writes a missing number as {@code null}; Gson would leave the whole field out. */
final class NullIsSent extends TypeAdapter<Long> {
    @Override
    public void write(JsonWriter out, Long value) throws IOException {
        boolean before = out.getSerializeNulls();
        out.setSerializeNulls(true);
        out.value(value);
        out.setSerializeNulls(before);
    }

    @Override
    public Long read(JsonReader in) throws IOException {
        if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
        }
        return in.nextLong();
    }
}
