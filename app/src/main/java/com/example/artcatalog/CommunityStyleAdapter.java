package com.example.artcatalog;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CommunityStyleAdapter extends RecyclerView.Adapter<CommunityStyleAdapter.ViewHolder> {

    private final List<CommunityStyle> styles;

    public CommunityStyleAdapter(List<CommunityStyle> styles) {
        this.styles = styles;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_community_style, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CommunityStyle style = styles.get(position);

        holder.tvStyleName.setText(style.styleName);
        holder.tvAuthor.setText(style.author);
        holder.tvDescription.setText(style.description);

        // Загрузка фото
        if (style.imageName.startsWith("content://") || style.imageName.startsWith("file://")) {
            Uri uri = Uri.parse(style.imageName);
            holder.ivImage.setImageURI(uri);  // ← показывает фото из галереи
        } else {
            // Для дефолтных drawable
            int resId = holder.itemView.getContext().getResources()
                    .getIdentifier(style.imageName, "drawable", holder.itemView.getContext().getPackageName());
            if (resId != 0) {
                holder.ivImage.setImageResource(resId);
            } else {
                holder.ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }
    }

    @Override
    public int getItemCount() {
        return styles.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvStyleName, tvAuthor, tvDescription;

        ViewHolder(View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.ivStyleImage);
            tvStyleName = itemView.findViewById(R.id.tvStyleName);
            tvAuthor = itemView.findViewById(R.id.tvAuthor);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }
    }
}