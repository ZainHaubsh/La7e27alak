package com.example.la7e27alak;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class Customer_ChatTo extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MessageAdapter messageAdapter;
    private List<Message> messageList;
    private DatabaseHelper dbHelper;
    private String shopID, customerID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_chat_to);

        dbHelper = new DatabaseHelper(this);

        getIntentData();

        initializeViews();

        loadShopName();
        loadMessages();
    }

    private void getIntentData() {
        Intent intent = getIntent();
        shopID = intent.getStringExtra("shopID");
        customerID = intent.getStringExtra("customerID");

        Log.d("Customer_ChatTo", "Received shopID: " + shopID + ", customerID: " + customerID);

        if (shopID == null || customerID == null) {
            Toast.makeText(this, "Invalid chat details. Please try again.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        ImageButton closeButton = findViewById(R.id.closeButton);
        ImageButton sendButton = findViewById(R.id.imageButton);
        EditText editText = findViewById(R.id.editTextTextPersonName2);

        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messageList);
        recyclerView.setAdapter(messageAdapter);

        closeButton.setOnClickListener(v -> finish());
        sendButton.setOnClickListener(v -> handleSendButton(editText));
    }

    private void handleSendButton(EditText editText) {
        String messageText = editText.getText().toString().trim();
        if (!messageText.isEmpty()) {
            dbHelper.addMessage(Integer.parseInt(customerID), Integer.parseInt(shopID), messageText);

            Message newMessage = new Message(messageText, true);
            messageList.add(newMessage);

            messageAdapter.notifyItemInserted(messageList.size() - 1);
            recyclerView.scrollToPosition(messageList.size() - 1);

            editText.setText("");
        }
    }

    private void loadShopName() {
        TextView shopNameTextView = findViewById(R.id.shopNameTextView);

        try {
            Cursor cursor = dbHelper.getUserById(Integer.parseInt(shopID));
            if (cursor != null && cursor.moveToFirst()) {
                String shopName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME));
                shopNameTextView.setText(shopName);
                cursor.close();
            } else {
                shopNameTextView.setText("Chat");
                Toast.makeText(this, "Shop name not found.", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e("Customer_ChatTo", "Error fetching shop name: ", e);
            shopNameTextView.setText("Chat");
        }
    }

    private void loadMessages() {
        messageList.clear();

        String query = "SELECT * FROM " + DatabaseHelper.TABLE_MESSAGES +
                " WHERE (" + DatabaseHelper.COLUMN_SENDER_ID + " = ? AND " + DatabaseHelper.COLUMN_RECEIVER_ID + " = ?) " +
                "OR (" + DatabaseHelper.COLUMN_SENDER_ID + " = ? AND " + DatabaseHelper.COLUMN_RECEIVER_ID + " = ?) " +
                "ORDER BY " + DatabaseHelper.COLUMN_TIMESTAMP + " ASC";

        Cursor cursor = dbHelper.getReadableDatabase().rawQuery(
                query,
                new String[]{customerID, shopID, shopID, customerID}
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                @SuppressLint("Range") String messageText = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_MESSAGE_TEXT));
                @SuppressLint("Range") String senderId = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_SENDER_ID));

                boolean isSent = senderId.equals(customerID);

                messageList.add(new Message(messageText, isSent));
            } while (cursor.moveToNext());
            cursor.close();
        }

        messageAdapter.notifyDataSetChanged();
        recyclerView.scrollToPosition(messageList.size() - 1);
    }
}
