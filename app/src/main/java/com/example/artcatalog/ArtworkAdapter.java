package com.example.artcatalog;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ArtworkAdapter extends RecyclerView.Adapter<ArtworkAdapter.ArtworkViewHolder> implements Filterable {

    private final List<Artwork> artworksFull;
    private List<Artwork> artworksFiltered;
    private final OnArtworkActionListener listener;

    public ArtworkAdapter(List<Artwork> artworks, OnArtworkActionListener listener) {
        this.artworksFull = new ArrayList<>(artworks);
        this.artworksFiltered = new ArrayList<>(artworks);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ArtworkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_artwork, parent, false);
        return new ArtworkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArtworkViewHolder holder, int position) {
        Artwork artwork = artworksFiltered.get(position);

        holder.title.setText(artwork.title);
        holder.artist.setText(artwork.artist + ", " + artwork.year);
        holder.description.setText(artwork.description.isEmpty() ? "" : artwork.description);

        // Загрузка локальной картинки
        if (!artwork.imageUrl.isEmpty()) {
            int resId = holder.itemView.getContext().getResources()
                    .getIdentifier(artwork.imageUrl, "drawable", holder.itemView.getContext().getPackageName());
            holder.image.setImageResource(resId != 0 ? resId : android.R.drawable.ic_menu_gallery);
        }

        // === КОРОТКИЙ КЛИК — ПОЛНОЭКРАННЫЙ ПРОСМОТР ===
        holder.card.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), FullImageActivity.class);
            intent.putExtra("image_name", artwork.imageUrl);
            holder.itemView.getContext().startActivity(intent);
        });

        // === ДОЛГОЕ НАЖАТИЕ — Редактировать / Удалить ===
        holder.card.setOnLongClickListener(v -> {
            listener.onLongClick(artwork);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return artworksFiltered.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                List<Artwork> filteredList = new ArrayList<>();
                if (constraint == null || constraint.length() == 0) {
                    filteredList.addAll(artworksFull);
                } else {
                    String filterPattern = constraint.toString().toLowerCase().trim();
                    for (Artwork item : artworksFull) {
                        if (item.title.toLowerCase().contains(filterPattern) ||
                                item.artist.toLowerCase().contains(filterPattern)) {
                            filteredList.add(item);
                        }
                    }
                }
                FilterResults results = new FilterResults();
                results.values = filteredList;
                return results;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                artworksFiltered.clear();
                artworksFiltered.addAll((List) results.values);
                notifyDataSetChanged();
            }
        };
    }

    static class ArtworkViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, artist, description;
        CardView card;

        public ArtworkViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.artImage);
            title = itemView.findViewById(R.id.artTitle);
            artist = itemView.findViewById(R.id.artArtist);
            description = itemView.findViewById(R.id.artDescription);
            card = itemView.findViewById(R.id.card);
        }
    }

    public interface OnArtworkActionListener {
        void onLongClick(Artwork artwork);
    }
}