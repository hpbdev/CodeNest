package com.example.tfg_hija.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tfg_hija.R;
import com.example.tfg_hija.models.Tag;
import java.util.List;

public class TagAdapter extends RecyclerView.Adapter<TagAdapter.TagViewHolder> {

    private List<Tag> tags;
    private OnTagClickListener listener;

    public interface OnTagClickListener {
        void onTagClick(int position);
    }

    public TagAdapter(List<Tag> tags) {
        this.tags = tags;
    }

    public void setOnTagClickListener(OnTagClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public TagViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tag, parent, false);
        return new TagViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TagViewHolder holder, int position) {
        Tag tag = tags.get(position);
        holder.bind(tag);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTagClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tags.size();
    }

    static class TagViewHolder extends RecyclerView.ViewHolder {

        TextView tvTagName;

        public TagViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTagName = itemView.findViewById(R.id.tv_tag_name);
        }

        public void bind(Tag tag) {
            tvTagName.setText(tag.getName());

            // ⚪ FORZAMOS EL BLANCO PURO (Independiente de temas o archivos de colores)
            int blancoReal = android.graphics.Color.WHITE;

            if (tag.isSelected()) {
                tvTagName.setBackgroundResource(R.drawable.tag_background_selected);
                // Aplicamos blanco también aquí para que resalte sobre el azul
                tvTagName.setTextColor(blancoReal);
            } else {
                tvTagName.setBackgroundResource(R.drawable.tag_background);
                // Aquí estaba el fallo: forzamos el blanco sobre tu fondo azul #1565C0
                tvTagName.setTextColor(blancoReal);
            }
        }

    }
}