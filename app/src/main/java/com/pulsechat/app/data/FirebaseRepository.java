package com.pulsechat.app.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

/**
 * Centralizes Firebase Authentication, Realtime Database, and Storage references.
 */
public class FirebaseRepository {
    public static final String NODE_USERS = "users";
    public static final String NODE_CHATS = "chats";
    public static final String NODE_MESSAGES = "messages";
    public static final String STORAGE_AVATARS = "avatars";
    public static final String DEFAULT_STATUS = "Available on PulseChat";

    private final FirebaseAuth auth;
    private final FirebaseDatabase database;
    private final FirebaseStorage storage;

    public FirebaseRepository() {
        this.auth = FirebaseAuth.getInstance();
        this.database = FirebaseDatabase.getInstance();
        this.storage = FirebaseStorage.getInstance();
    }

    public FirebaseAuth getAuth() {
        return auth;
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public String getCurrentUid() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public DatabaseReference getUsersRef() {
        return database.getReference().child(NODE_USERS);
    }

    public DatabaseReference getUserRef(String uid) {
        return getUsersRef().child(uid);
    }

    public DatabaseReference getChatMessagesRef(String roomId) {
        return database.getReference()
                .child(NODE_CHATS)
                .child(roomId)
                .child(NODE_MESSAGES);
    }

    public StorageReference getAvatarStorageRef(String uid) {
        return storage.getReference().child(STORAGE_AVATARS).child(uid);
    }

    /**
     * Builds a room identifier scoped to an owner and a conversation partner.
     */
    public static String buildRoomId(String ownerUid, String peerUid) {
        if (ownerUid == null || peerUid == null) {
            throw new IllegalArgumentException("User IDs must not be null");
        }
        return ownerUid + "_" + peerUid;
    }
}
