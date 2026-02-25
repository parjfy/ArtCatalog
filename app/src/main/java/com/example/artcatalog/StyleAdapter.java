package com.example.artcatalog;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StyleAdapter extends RecyclerView.Adapter<StyleAdapter.ViewHolder> {

    private final List<Style> styles;
    private final OnStyleClickListener listener;

    public interface OnStyleClickListener {
        void onStyleClick(Style style);
    }

    public StyleAdapter(List<Style> styles, OnStyleClickListener listener) {
        this.styles = styles;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_genre, parent, false); // или item_style, если у тебя отдельный
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Style style = styles.get(position);

        holder.name.setText(style.name);
        holder.description.setText(style.description);

        // Загрузка фото
        int resId = holder.itemView.getContext().getResources()
                .getIdentifier(style.imageName, "drawable", holder.itemView.getContext().getPackageName());

        if (resId != 0) {
            holder.image.setImageResource(resId);
        } else {
            holder.image.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onStyleClick(style);
        });
    }

    @Override
    public int getItemCount() {
        return styles.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, description;

        ViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.genreImage); // или R.id.ivStyleImage
            name = itemView.findViewById(R.id.genreName);
            description = itemView.findViewById(R.id.genreDescription);
        }
    }
}