package com.example.artcatalog;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GenreAdapter extends RecyclerView.Adapter<GenreAdapter.GenreViewHolder> {

    private final List<Genre> genres;
    private final OnGenreClickListener listener;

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
        holder.description.setText(getShortDescription(genre.name));

        int imageRes;

        switch (genre.name) {
            case "Ренессанс":
                imageRes = R.drawable.mona_lisa;
                holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.renaissance));
                break;
            case "Барокко":
                imageRes = R.drawable.night_watch;
                holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.barocco));
                break;
            case "Импрессионизм":
                imageRes = R.drawable.impression_sunrise;
                holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.impressionism));
                break;
            case "Реализм":
                imageRes = R.drawable.girl_with_peaches;
                holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.realism));
                break;
            case "Модернизм":
                imageRes = R.drawable.the_kiss;
                holder.card.setCardBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.modernism));
                break;
            default:
                imageRes = R.drawable.mona_lisa;
        }

        holder.image.setImageResource(imageRes);

        holder.itemView.setOnClickListener(v -> listener.onClick(genre));
    }

    private String getShortDescription(String name) {
        switch (name) {
            case "Ренессанс": return "Возрождение, гармония, реализм";
            case "Барокко": return "Динамика, пышность, эмоции";
            case "Импрессионизм": return "Свет, момент, быстрые мазки";
            case "Реализм": return "Правдивое изображение жизни";
            case "Модернизм": return "Эксперименты с формой";
            default: return "";
        }
    }

    @Override
    public int getItemCount() {
        return genres.size();
    }

    static class GenreViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        ImageView image;
        TextView name, description;

        public GenreViewHolder(@NonNull View itemView) {
            super(itemView);
            card = (CardView) itemView;
            image = itemView.findViewById(R.id.genreImage);
            name = itemView.findViewById(R.id.genreName);
            description = itemView.findViewById(R.id.genreDescription);
        }
    }

    public interface OnGenreClickListener {
        void onClick(Genre genre);
    }
}