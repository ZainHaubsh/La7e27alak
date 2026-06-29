package com.example.la7e27alak;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

        private List<String> productDescriptions;

        public ProductAdapter(List<String> productDescriptions) {
            this.productDescriptions = productDescriptions;
        }

        public static class ProductViewHolder extends RecyclerView.ViewHolder {
            public TextView productTextView;

            public ProductViewHolder(View itemView) {
                super(itemView);
            }
        }

        @Override
        public ProductViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.product_item, parent, false);
            return new ProductViewHolder(itemView);
        }


    @Override
        public void onBindViewHolder(ProductViewHolder holder, int position) {
            // Set the product description for each item
            holder.productTextView.setText(productDescriptions.get(position));
        }

        @Override
        public int getItemCount() {
            return productDescriptions.size();
        }
    }
