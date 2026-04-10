package com.example.tfg_hija.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tfg_hija.R;
import com.example.tfg_hija.models.FeedItem;
import java.util.List;

/**
 * ADAPTADOR PRINCIPAL DE PUBLICACIONES (Guías y Discusiones)
 */
public class FeedAdapter extends RecyclerView.Adapter<FeedAdapter.ViewHolder> {

    private List<FeedItem> items;
    private Context context;
    private OnItemClickListener listener;

    /**
     * INTERFAZ DE COMUNICACIÓN (Callbacks)
     * El adaptador no debe saber cómo se guardan las cosas en la Base de Datos.
     * Solo detecta el "clic" y le avisa al Fragment/Activity que es quien manda.
     */
    public interface OnItemClickListener {
        void onItemClick(FeedItem item);
        void onShareClick(FeedItem item);
        void onSaveClick(FeedItem item);
        void onLikeClick(FeedItem item);
    }

    public FeedAdapter(List<FeedItem> items, Context context, OnItemClickListener listener) {
        this.items = items;
        this.context = context;
        this.listener = listener;
    }

    public void updateItems(List<FeedItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_feed, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FeedItem item = items.get(position);

        // Volcamos la información de texto
        holder.tvTitle.setText(item.getTitle());
        holder.tvContent.setText(item.getContent());
        holder.tvLikes.setText(String.valueOf(item.getLikes()));
        holder.tvViews.setText(String.valueOf(item.getViews()));
        holder.tvAuthor.setText("Por: " + item.getAuthor());

        String tagName = (item.getTag() != null) ? item.getTag() : "GENERAL";

        // Distinguimos visualmente Guías de Discusiones
        if (item.getType() == FeedItem.TYPE_GUIDE) {
            holder.tvTag.setText("GUÍA • " + tagName);
            holder.tvTag.setTextColor(Color.parseColor("#F57C00")); // Naranja
            holder.ivIcon.setImageResource(android.R.drawable.ic_menu_info_details);
        } else {
            holder.tvTag.setText("DEBATE • " + tagName);
            holder.tvTag.setTextColor(ContextCompat.getColor(context, R.color.colorPrimary)); // Azul
            holder.ivIcon.setImageResource(android.R.drawable.ic_menu_agenda);
        }

        // LÓGICA DE ESTADOS (Guardado y Like)
        // Usamos ContextCompat para acceder a los colores de forma segura según la versión de Android
        int colorAzul = ContextCompat.getColor(context, R.color.colorPrimary);
        int colorGris = ContextCompat.getColor(context, android.R.color.darker_gray);

        if (item.isSaved()) {
            holder.btnSave.setImageResource(R.drawable.ic_bookmark_filled);
            holder.btnSave.setColorFilter(colorAzul);
        } else {
            holder.btnSave.setImageResource(R.drawable.ic_bookmark_outline);
            holder.btnSave.setColorFilter(colorGris);
        }

        if (item.isLiked()) {
            holder.btnLike.setImageResource(R.drawable.ic_like_filled);
            holder.btnLike.setColorFilter(colorAzul);
        } else {
            holder.btnLike.setImageResource(R.drawable.ic_like_outline);
            holder.btnLike.setColorFilter(colorGris);
        }

        // Asignamos los listeners llamando a nuestra interfaz
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
        holder.btnLike.setOnClickListener(v -> listener.onLikeClick(item));
        holder.btnSave.setOnClickListener(v -> listener.onSaveClick(item));
        holder.btnShare.setOnClickListener(v -> listener.onShareClick(item));
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvAuthor, tvLikes, tvViews, tvTag;
        ImageView ivIcon, btnLike, btnSave, btnShare;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_post_title);
            tvContent = itemView.findViewById(R.id.tv_post_content);
            tvAuthor = itemView.findViewById(R.id.tv_author_name);
            tvLikes = itemView.findViewById(R.id.tv_likes_count);
            tvViews = itemView.findViewById(R.id.tv_views_count);
            tvTag = itemView.findViewById(R.id.tv_main_tag);
            ivIcon = itemView.findViewById(R.id.iv_type_icon);
            btnLike = itemView.findViewById(R.id.btn_like);
            btnSave = itemView.findViewById(R.id.btn_save);
            btnShare = itemView.findViewById(R.id.btn_share);
        }
    }
}