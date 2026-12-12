package com.pulsechat.app.model;

/**
 * Represents a single text message exchanged inside a one-on-one chat room.
 */
public class ChatMessage {
    private String messageId;
    private String text;
    private String senderId;
    private long timestamp;

    /**
     * Required empty constructor for Firebase Realtime Database deserialization.
     */
    public ChatMessage() {
    }

    public ChatMessage(String messageId, String text, String senderId, long timestamp) {
        this.messageId = messageId;
        this.text = text;
        this.senderId = senderId;
        this.timestamp = timestamp;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
