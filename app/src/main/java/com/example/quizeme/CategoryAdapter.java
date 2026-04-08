package com.example.quizeme;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

        private final Context context;
        private final List<CategoryModel> categoryList;

        public CategoryAdapter(Context context, List<CategoryModel> categoryList) {
                this.context = context;
                this.categoryList = categoryList;
        }

        @NonNull
        @Override
        public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View view = LayoutInflater.from(context)
                        .inflate(R.layout.item_category, parent, false); // Use your actual layout name
                return new CategoryViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
                CategoryModel model = categoryList.get(position);

                holder.textView.setText(model.getCategoryName());

                if (model.getCategoryImage() != null && !model.getCategoryImage().isEmpty()) {
                        Glide.with(context)
                                .load(model.getCategoryImage())

                                .into(holder.imageView);
                } else {
                        holder.imageView.setImageResource(R.drawable.avatar); // Default image
                }

                holder.itemView.setOnClickListener(v -> {
                        Intent intent = new Intent(context, KaushikActivity.class);
                        intent.putExtra("catId", model.getCategoryId());
                        context.startActivity(intent);
                });
        }

        @Override
        public int getItemCount() {
                return categoryList != null ? categoryList.size() : 0;
        }

        static class CategoryViewHolder extends RecyclerView.ViewHolder {
                final ImageView imageView;
                final TextView textView;

                public CategoryViewHolder(@NonNull View itemView) {
                        super(itemView);
                        imageView = itemView.findViewById(R.id.image); // Use your actual ID
                        textView = itemView.findViewById(R.id.Category);   // Use your actual ID
                }
        }
}
