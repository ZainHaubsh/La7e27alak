package com.example.la7e27alak;

import static com.example.la7e27alak.DatabaseHelper.COLUMN_MESSAGE_ID;
import static com.example.la7e27alak.DatabaseHelper.COLUMN_MESSAGE_TEXT;
import static com.example.la7e27alak.DatabaseHelper.COLUMN_RECEIVER_ID;
import static com.example.la7e27alak.DatabaseHelper.COLUMN_SENDER_ID;
import static com.example.la7e27alak.DatabaseHelper.TABLE_MESSAGES;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class Customer_MainChatting extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private String customerID;
    private String customerName;
    private String customerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_main_chatting);

        dbHelper = new DatabaseHelper(this);
        RecyclerView chatListRecyclerView = findViewById(R.id.chatListRecyclerView);
        chatListRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        ImageView settingsButton = findViewById(R.id.settingsIcon);
        ImageView profileButton = findViewById(R.id.userIcon);
        ImageView chattingButton = findViewById(R.id.chattingIcon);
        ImageView homeButton = findViewById(R.id.homeIcon);

        loadCustomerData();
        List<Chat> chats = loadChatsForUser(customerID);

        if (chats.isEmpty()) {
            Toast.makeText(this, "No chats available.", Toast.LENGTH_SHORT).show();
        }

        ChatListAdapter chatListAdapter = new ChatListAdapter(chats, chat -> {
            Intent intent = new Intent(Customer_MainChatting.this, Customer_ChatTo.class);
            intent.putExtra("shopID", chat.getShopID());
            intent.putExtra("customerID", chat.getCustomerID());
            startActivity(intent);
        });

        chatListRecyclerView.setAdapter(chatListAdapter);

        settingsButton.setOnClickListener(v -> navigateToSettings());
        profileButton.setOnClickListener(v -> navigateToProfile());
        homeButton.setOnClickListener(v -> navigateToHome());
        chattingButton.setOnClickListener(v -> navigateToChatting());
    }

    private void loadCustomerData() {
        customerName = getIntent().getStringExtra("customerName");
        customerEmail = getIntent().getStringExtra("customerEmail");
        customerID = getIntent().getStringExtra("customerID");

        if (customerID == null || customerID.isEmpty()) {
            Toast.makeText(this, "User ID not found. Please log in again.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void navigateToSettings() {
        Intent intent = new Intent(this, Customer_Settings.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }

    private void navigateToProfile() {
        Intent intent = new Intent(this, Customer_Profile.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }

    private void navigateToHome() {
        Intent intent = new Intent(this, Customer_Home.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }

    private void navigateToChatting() {
        Intent intent = new Intent(this, Customer_MainChatting.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerID);
        startActivity(intent);
    }

    private List<Chat> loadChatsForUser(String customerID) {
        List<Chat> chats = new ArrayList<>();

        String query = "SELECT DISTINCT " +
                "CASE WHEN " + COLUMN_SENDER_ID + " = ? THEN " + COLUMN_RECEIVER_ID + " ELSE " + COLUMN_SENDER_ID + " END AS chatPartnerId, " +
                "MAX(" + COLUMN_MESSAGE_ID + ") AS lastMessageId " +
                "FROM " + TABLE_MESSAGES +
                " WHERE " + COLUMN_SENDER_ID + " = ? OR " + COLUMN_RECEIVER_ID + " = ? " +
                "GROUP BY chatPartnerId";

        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(query, new String[]{customerID, customerID, customerID});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                @SuppressLint("Range") String chatPartnerId = cursor.getString(cursor.getColumnIndex("chatPartnerId"));
                @SuppressLint("Range") String lastMessageId = cursor.getString(cursor.getColumnIndex("lastMessageId"));

                String lastMessageQuery = "SELECT " + COLUMN_MESSAGE_TEXT + " FROM " + TABLE_MESSAGES + " WHERE " + COLUMN_MESSAGE_ID + " = ?";
                Cursor lastMessageCursor = dbHelper.getReadableDatabase().rawQuery(lastMessageQuery, new String[]{lastMessageId});
                String lastMessage = lastMessageCursor.moveToFirst() ? lastMessageCursor.getString(0) : "";
                lastMessageCursor.close();

                String chatName = dbHelper.getUserNameById(chatPartnerId);

                chats.add(new Chat(lastMessageId, chatPartnerId, customerID, chatName, lastMessage));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return chats;
    }
}
