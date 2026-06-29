package com.example.la7e27alak;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

public class Customer_Favourites extends AppCompatActivity {

    private RecyclerView favoritesRecyclerView;
    private DatabaseHelper dbHelper;
    private int customerId;
    private String customerName;
    private String customerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_favourites);

        favoritesRecyclerView = findViewById(R.id.favoritesRecyclerView);
        dbHelper = new DatabaseHelper(this);

        loadCustomerData();
        loadFavorites();
        setupBottomNavigation();
    }

    private void loadCustomerData() {
        customerName = getIntent().getStringExtra("customerName");
        customerEmail = getIntent().getStringExtra("customerEmail");
        customerId = Integer.parseInt(Objects.requireNonNull(getIntent().getStringExtra("customerID")));
    }

    private void loadFavorites() {
        Cursor cursor = dbHelper.getFavoritesByCustomerId(customerId);
        if (cursor != null && cursor.getCount() > 0) {
            favoritesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            favoritesRecyclerView.setAdapter(new FavoritesCursorAdapter(cursor));
        } else {
            Toast.makeText(this, "You have no favorite shops.", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupBottomNavigation() {
        ImageView homeIcon = findViewById(R.id.homeIcon);
        ImageView settingsIcon = findViewById(R.id.settingsIcon);
        ImageView userIcon = findViewById(R.id.userIcon);
        ImageView chattingIcon = findViewById(R.id.chattingIcon);

        homeIcon.setOnClickListener(v -> navigateToHome(customerName, customerEmail, String.valueOf(customerId)));
        settingsIcon.setOnClickListener(v -> navigateToSettings(customerName, customerEmail, String.valueOf(customerId)));
        userIcon.setOnClickListener(v -> navigateToProfile(customerName, customerEmail, String.valueOf(customerId)));
        chattingIcon.setOnClickListener(v -> navigateToChatting());
    }

    private void navigateToHome(String customerName, String customerEmail, String loggedId) {
        Intent intent = new Intent(this, Customer_Home.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", loggedId);
        startActivity(intent);
    }

    private void navigateToSettings(String customerName, String customerEmail, String loggedId) {
        Intent intent = new Intent(this, Customer_Settings.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", loggedId);
        startActivity(intent);
    }

    private void navigateToProfile(String customerName, String customerEmail, String loggedId) {
        Intent intent = new Intent(this, Customer_Profile.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", loggedId);
        startActivity(intent);
    }

    private void navigateToChatting() {
        Intent intent = new Intent(this, Customer_Favourites.class);
        intent.putExtra("customerName", customerName);
        intent.putExtra("customerEmail", customerEmail);
        intent.putExtra("customerID", customerId);
        startActivity(intent);
    }

    class FavoritesCursorAdapter extends RecyclerView.Adapter<FavoritesCursorAdapter.FavoriteViewHolder> {

        private final Cursor cursor;

        public FavoritesCursorAdapter(Cursor cursor) {
            this.cursor = cursor;
        }

        @NonNull
        @Override
        public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.favorite_item, parent, false);
            return new FavoriteViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
            if (cursor.moveToPosition(position)) {
                int shopId = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FAVORITE_SHOP_ID));
                Cursor shopCursor = dbHelper.getUserById(shopId);
                if (shopCursor != null && shopCursor.moveToFirst()) {
                    holder.shopNameText.setText(shopCursor.getString(shopCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USERNAME)));
                    holder.shopLocationText.setText(shopCursor.getString(shopCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ADDRESS)));

                    holder.itemView.setOnClickListener(v -> {
                        Intent intent = new Intent(Customer_Favourites.this, Customer_ProductInfo.class);
                        intent.putExtra("shopId", String.valueOf(shopId));
                        startActivity(intent);
                    });

                    shopCursor.close();
                }
            }
        }

        @Override
        public int getItemCount() {
            return cursor.getCount();
        }

        class FavoriteViewHolder extends RecyclerView.ViewHolder {
            TextView shopNameText, shopLocationText;

            public FavoriteViewHolder(@NonNull View itemView) {
                super(itemView);
                shopNameText = itemView.findViewById(R.id.shopNameText);
                shopLocationText = itemView.findViewById(R.id.shopLocationText);
            }
        }
    }
}
