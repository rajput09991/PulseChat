package com.pulsechat.app.ui.main;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pulsechat.app.R;
import com.pulsechat.app.model.UserProfile;
import com.pulsechat.app.ui.chat.ChatActivity;
import com.pulsechat.app.util.ValidationUtils;
import com.squareup.picasso.Picasso;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

/**
 * Renders the list of available PulseChat contacts and opens a conversation when tapped.
 */
public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {
    private final Context context;
    private final List<UserProfile> contacts;

    public ContactAdapter(Context context, List<UserProfile> contacts) {
        this.context = context;
        this.contacts = contacts;
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        UserProfile contact = contacts.get(position);
        holder.nameView.setText(contact.getDisplayName());
        holder.statusView.setText(contact.getStatusText());

        if (ValidationUtils.isNonEmpty(contact.getAvatarUrl())) {
            Picasso.get()
                    .load(contact.getAvatarUrl())
                    .placeholder(R.drawable.ic_default_avatar)
                    .error(R.drawable.ic_default_avatar)
                    .into(holder.avatarView);
        } else {
            holder.avatarView.setImageResource(R.drawable.ic_default_avatar);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChatActivity.class);
            intent.putExtra(ChatActivity.EXTRA_PEER_UID, contact.getUid());
            intent.putExtra(ChatActivity.EXTRA_PEER_NAME, contact.getDisplayName());
            intent.putExtra(ChatActivity.EXTRA_PEER_AVATAR, contact.getAvatarUrl());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    static class ContactViewHolder extends RecyclerView.ViewHolder {
        final CircleImageView avatarView;
        final TextView nameView;
        final TextView statusView;

        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarView = itemView.findViewById(R.id.contactAvatar);
            nameView = itemView.findViewById(R.id.contactName);
            statusView = itemView.findViewById(R.id.contactStatus);
        }
    }
}
