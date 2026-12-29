package com.example.goodphone.data.model;

/** Tokens and account of one sign-in. */
public class Session {
    public User user;
    public String accessToken;
    public String refreshToken;
    public long expiresIn;

    public boolean isUsable() {
        return user != null && accessToken != null && refreshToken != null;
    }
}
