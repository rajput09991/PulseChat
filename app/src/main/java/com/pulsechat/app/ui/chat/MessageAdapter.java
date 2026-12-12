package com.pulsechat.app.ui.chat;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pulsechat.app.R;
import com.pulsechat.app.model.ChatMessage;
import com.pulsechat.app.util.TimeUtils;
import com.pulsechat.app.util.ValidationUtils;
import com.squareup.picasso.Picasso;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Displays outgoing and incoming chat bubbles in a conversation thread.
 */
public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int VIEW_TYPE_OUTGOING = 1;
    private static final int VIEW_TYPE_INCOMING = 2;

    public interface OnMessageLongClickListener {
        void onDeleteRequested(ChatMessage message);
    }

    private final Context context;
    private final String currentUserId;
    private final List<ChatMessage> messages;
    private final OnMessageLongClickListener longClickListener;

    private String senderAvatarUrl = "";
    private String receiverAvatarUrl = "";

    public MessageAdapter(Context context,
                          String currentUserId,
                          String receiverAvatarUrl,
                          List<ChatMessage> messages,
                          OnMessageLongClickListener longClickListener) {
        this.context = context;
        this.currentUserId = currentUserId;
        this.receiverAvatarUrl = receiverAvatarUrl != null ? receiverAvatarUrl : "";
        this.messages = messages;
        this.longClickListener = longClickListener;
    }

    public void setSenderAvatarUrl(String senderAvatarUrl) {
        this.senderAvatarUrl = senderAvatarUrl != null ? senderAvatarUrl : "";
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage message = messages.get(position);
        if (currentUserId != null && currentUserId.equals(message.getSenderId())) {
            return VIEW_TYPE_OUTGOING;
        }
        return VIEW_TYPE_INCOMING;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        if (viewType == VIEW_TYPE_OUTGOING) {
            View view = inflater.inflate(R.layout.item_message_outgoing, parent, false);
            return new MessageViewHolder(view, R.id.outgoingAvatar, R.id.outgoingMessageText, R.id.outgoingTimeText);
        }
        View view = inflater.inflate(R.layout.item_message_incoming, parent, false);
        return new MessageViewHolder(view, R.id.incomingAvatar, R.id.incomingMessageText, R.id.incomingTimeText);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        MessageViewHolder viewHolder = (MessageViewHolder) holder;
        viewHolder.messageText.setText(message.getText());
        viewHolder.timeText.setText(TimeUtils.formatMessageTime(message.getTimestamp()));

        String avatarUrl = getItemViewType(position) == VIEW_TYPE_OUTGOING
                ? senderAvatarUrl
                : receiverAvatarUrl;
        bindAvatar(viewHolder.avatarView, avatarUrl);

        viewHolder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onDeleteRequested(message);
                return true;
            }
            return false;
        });
    }

    private void bindAvatar(CircleImageView imageView, String avatarUrl) {
        if (ValidationUtils.isNonEmpty(avatarUrl)) {
            Picasso.get()
                    .load(avatarUrl)
                    .placeholder(R.drawable.ic_default_avatar)
                    .error(R.drawable.ic_default_avatar)
                    .into(imageView);
        } else {
            imageView.setImageResource(R.drawable.ic_default_avatar);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        final CircleImageView avatarView;
        final TextView messageText;
        final TextView timeText;

        MessageViewHolder(@NonNull View itemView, int avatarId, int textId, int timeId) {
            super(itemView);
            avatarView = itemView.findViewById(avatarId);
            messageText = itemView.findViewById(textId);
            timeText = itemView.findViewById(timeId);
        }
    }
}
