package com.example.artcatalog;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GenreAdapter extends RecyclerView.Adapter<GenreAdapter.GenreViewHolder> {

    private final List<Genre> genres;
    private final OnGenreClickListener listener;

    public interface OnGenreClickListener {
        void onClick(Genre genre);
    }

    public GenreAdapter(List<Genre> genres, OnGenreClickListener listener) {
        this.genres = genres;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GenreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_genre, parent, false);
        return new GenreViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GenreViewHolder holder, int position) {
        Genre genre = genres.get(position);

        holder.name.setText(genre.name);
        holder.description.setText(genre.description);

        // Загружаем твою картинку из drawable
        int resId = holder.itemView.getContext().getResources()
                .getIdentifier(genre.imageName, "drawable",
                        holder.itemView.getContext().getPackageName());

        if (resId != 0) {
            holder.image.setImageResource(resId);
        } else {
            holder.image.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.itemView.setOnClickListener(v -> listener.onClick(genre));
    }

    @Override
    public int getItemCount() {
        return genres.size();
    }

    static class GenreViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name, description;

        public GenreViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.genreImage);
            name = itemView.findViewById(R.id.genreName);
            description = itemView.findViewById(R.id.genreDescription);
        }
    }
}