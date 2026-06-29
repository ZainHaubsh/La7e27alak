package com.example.la7e27alak;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.la7e27alak.Message;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private List<Message> messageList;

        static class MessageViewHolder extends RecyclerView.ViewHolder {
            TextView sentMessageTextView;
            TextView receivedMessageTextView;

            public MessageViewHolder(@NonNull View itemView) {
                super(itemView);
                sentMessageTextView = itemView.findViewById(R.id.sentMessageTextView);
                receivedMessageTextView = itemView.findViewById(R.id.receivedMessageTextView);
            }
        }


    public MessageAdapter(List<Message> messages) {
        this.messageList = messages;
    }

    @Override
    public MessageViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.message_item, parent, false);
        return new MessageViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messageList.get(position);

        if (message.isSent()) {
            // Display sent message
            holder.sentMessageTextView.setVisibility(View.VISIBLE);
            holder.receivedMessageTextView.setVisibility(View.GONE);
            holder.sentMessageTextView.setText(message.getText());
        } else {
            // Display received message
            holder.receivedMessageTextView.setVisibility(View.VISIBLE);
            holder.sentMessageTextView.setVisibility(View.GONE);
            holder.receivedMessageTextView.setText(message.getText());
        }
    }




    @Override
    public int getItemCount() {
        return messageList.size();
    }
}
