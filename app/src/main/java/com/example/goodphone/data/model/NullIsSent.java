package com.example.goodphone.data.model;

import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;

/** Writes a missing value as {@code null}; Gson would leave the whole field out. */
final class NullIsSent implements TypeAdapterFactory {
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
        TypeAdapter<T> usual = gson.getAdapter(type);
        return new TypeAdapter<T>() {
            @Override
            public void write(JsonWriter out, T value) throws IOException {
                boolean before = out.getSerializeNulls();
                out.setSerializeNulls(true);
                usual.write(out, value);
                out.setSerializeNulls(before);
            }

            @Override
            public T read(JsonReader in) throws IOException {
                return usual.read(in);
            }
        };
    }
}
