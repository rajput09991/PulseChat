package com.pulsechat.app.ui.chat;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.pulsechat.app.R;
import com.pulsechat.app.data.FirebaseRepository;
import com.pulsechat.app.model.ChatMessage;
import com.pulsechat.app.model.UserProfile;
import com.pulsechat.app.util.ValidationUtils;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Real-time one-on-one messaging screen between the current user and a selected contact.
 */
public class ChatActivity extends AppCompatActivity {
    public static final String EXTRA_PEER_UID = "extra_peer_uid";
    public static final String EXTRA_PEER_NAME = "extra_peer_name";
    public static final String EXTRA_PEER_AVATAR = "extra_peer_avatar";

    private final List<ChatMessage> messageList = new ArrayList<>();
    private MessageAdapter messageAdapter;
    private RecyclerView messagesRecycler;
    private EditText messageInput;

    private FirebaseRepository repository;
    private DatabaseReference senderMessagesRef;
    private DatabaseReference receiverMessagesRef;
    private ValueEventListener messagesListener;

    private String currentUid;
    private String peerUid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        repository = new FirebaseRepository();
        currentUid = repository.getCurrentUid();
        peerUid = getIntent().getStringExtra(EXTRA_PEER_UID);
        String peerName = getIntent().getStringExtra(EXTRA_PEER_NAME);
        String peerAvatar = getIntent().getStringExtra(EXTRA_PEER_AVATAR);

        if (currentUid == null || peerUid == null) {
            finish();
            return;
        }

        CircleImageView peerAvatarView = findViewById(R.id.chatPeerAvatar);
        TextView peerNameView = findViewById(R.id.chatPeerName);
        ImageButton backButton = findViewById(R.id.chatBackButton);
        messageInput = findViewById(R.id.chatMessageInput);
        CardView sendButton = findViewById(R.id.chatSendButton);
        messagesRecycler = findViewById(R.id.chatMessagesRecycler);

        peerNameView.setText(peerName != null ? peerName : "");
        if (ValidationUtils.isNonEmpty(peerAvatar)) {
            Picasso.get()
                    .load(peerAvatar)
                    .placeholder(R.drawable.ic_default_avatar)
                    .error(R.drawable.ic_default_avatar)
                    .into(peerAvatarView);
        } else {
            peerAvatarView.setImageResource(R.drawable.ic_default_avatar);
        }

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        messagesRecycler.setLayoutManager(layoutManager);

        messageAdapter = new MessageAdapter(
                this,
                currentUid,
                peerAvatar,
                messageList,
                this::confirmDeleteMessage
        );
        messagesRecycler.setAdapter(messageAdapter);

        String senderRoom = FirebaseRepository.buildRoomId(currentUid, peerUid);
        String receiverRoom = FirebaseRepository.buildRoomId(peerUid, currentUid);
        senderMessagesRef = repository.getChatMessagesRef(senderRoom);
        receiverMessagesRef = repository.getChatMessagesRef(receiverRoom);

        loadCurrentUserAvatar();
        subscribeToMessages();

        backButton.setOnClickListener(v -> finish());
        sendButton.setOnClickListener(v -> sendMessage());
    }

    private void loadCurrentUserAvatar() {
        repository.getUserRef(currentUid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                UserProfile profile = snapshot.getValue(UserProfile.class);
                if (profile != null) {
                    messageAdapter.setSenderAvatarUrl(profile.getAvatarUrl());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Non-fatal: fallback avatar remains displayed.
            }
        });
    }

    private void subscribeToMessages() {
        messagesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messageList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    ChatMessage message = child.getValue(ChatMessage.class);
                    if (message != null) {
                        if (message.getMessageId() == null) {
                            message.setMessageId(child.getKey());
                        }
                        messageList.add(message);
                    }
                }
                messageAdapter.notifyDataSetChanged();
                if (!messageList.isEmpty()) {
                    messagesRecycler.scrollToPosition(messageList.size() - 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ChatActivity.this,
                        R.string.error_loading_messages,
                        Toast.LENGTH_SHORT).show();
            }
        };
        senderMessagesRef.addValueEventListener(messagesListener);
    }

    private void sendMessage() {
        String text = messageInput.getText().toString().trim();
        if (!ValidationUtils.isNonEmpty(text)) {
            Toast.makeText(this, R.string.error_empty_message, Toast.LENGTH_SHORT).show();
            return;
        }

        messageInput.setText("");
        String messageId = senderMessagesRef.push().getKey();
        if (messageId == null) {
            return;
        }

        ChatMessage message = new ChatMessage(messageId, text, currentUid, System.currentTimeMillis());
        senderMessagesRef.child(messageId).setValue(message)
                .addOnSuccessListener(unused ->
                        receiverMessagesRef.child(messageId).setValue(message));
    }

    private void confirmDeleteMessage(ChatMessage message) {
        if (message.getMessageId() == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_message_title)
                .setMessage(R.string.delete_message_prompt)
                .setPositiveButton(R.string.action_delete, (dialog, which) ->
                        senderMessagesRef.child(message.getMessageId()).removeValue())
                .setNegativeButton(R.string.action_cancel, (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (senderMessagesRef != null && messagesListener != null) {
            senderMessagesRef.removeEventListener(messagesListener);
        }
    }
}
