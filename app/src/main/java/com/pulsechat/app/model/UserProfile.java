package com.pulsechat.app.model;

/**
 * Represents a registered user's public profile stored in Firebase Realtime Database.
 */
public class UserProfile {
    private String uid;
    private String displayName;
    private String email;
    private String avatarUrl;
    private String statusText;
    private String lastMessage;

    /**
     * Required empty constructor for Firebase Realtime Database deserialization.
     */
    public UserProfile() {
    }

    public UserProfile(String uid, String displayName, String email, String avatarUrl, String statusText) {
        this.uid = uid;
        this.displayName = displayName;
        this.email = email;
        this.avatarUrl = avatarUrl;
        this.statusText = statusText;
        this.lastMessage = "";
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }
}
