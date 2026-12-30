package com.example.goodphone.data.model;

import java.util.List;

/** A stretch of one chat, oldest message first. */
public class ChatMessages {
    public List<ChatMessage> items;
    /** Whether more follow in the direction that was asked for. */
    public boolean hasMore;
}
