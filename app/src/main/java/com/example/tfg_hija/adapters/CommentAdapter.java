package com.example.tfg_hija.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tfg_hija.R;
import com.example.tfg_hija.models.Comment;
import com.example.tfg_hija.utils.AvatarUtils; // IMPORTAMOS NUESTRA UTILIDAD

import java.util.List;

/**
 * ADAPTADOR DE COMENTARIOS
 * Conecta los datos (List<Comment>) con la interfaz gráfica (item_comment.xml).
 */
public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private List<Comment> comments;

    public CommentAdapter(List<Comment> comments) {
        this.comments = comments;
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflamos el XML de cada fila (item) para convertirlo en una Vista de Android
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comment, parent, false);
        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {
        Comment comment = comments.get(position);
        holder.bind(comment);

        // LÓGICA DE INTERACCIÓN: Like en comentario
        holder.btnLike.setOnClickListener(v -> {
            comment.setLiked(!comment.isLiked());
            if (comment.isLiked()) {
                comment.setLikes(comment.getLikes() + 1);
                holder.btnLike.setImageResource(R.drawable.ic_like_filled);
            } else {
                comment.setLikes(comment.getLikes() - 1);
                holder.btnLike.setImageResource(R.drawable.ic_like_outline);
            }
            holder.tvLikes.setText(String.valueOf(comment.getLikes()));
        });
    }

    @Override
    public int getItemCount() {
        return comments != null ? comments.size() : 0;
    }

    public void updateComments(List<Comment> newComments) {
        comments = newComments;
        // Notificamos al RecyclerView que los datos han cambiado para que se repinte
        notifyDataSetChanged();
    }

    /**
     * PATRÓN VIEWHOLDER
     * Guarda las referencias a las vistas (TextViews, ImageViews) de cada fila.
     * ¿Por qué? Porque hacer findViewById() repetidamente al hacer scroll consumiría
     * muchísima batería y CPU. Esto hace que el scroll vaya a 60fps constantes.
     */
    static class CommentViewHolder extends RecyclerView.ViewHolder {

        ImageView userImage, btnLike;
        TextView userName, commentText, commentDate, tvLikes;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);
            userImage = itemView.findViewById(R.id.user_image);
            userName = itemView.findViewById(R.id.user_name);
            commentText = itemView.findViewById(R.id.comment_text);
            commentDate = itemView.findViewById(R.id.comment_date);
            btnLike = itemView.findViewById(R.id.btn_like);
            tvLikes = itemView.findViewById(R.id.tv_likes);
        }

        public void bind(Comment comment) {
            userName.setText(comment.getUserName());
            commentText.setText(comment.getText());
            commentDate.setText(comment.getCreatedAt());
            tvLikes.setText(String.valueOf(comment.getLikes()));

            // Configuramos el icono de Like según su estado
            btnLike.setImageResource(comment.isLiked() ? R.drawable.ic_like_filled : R.drawable.ic_like_outline);

            // REFACTORIZACIÓN DRY (Don't Repeat Yourself)
            // Delegamos la decisión de qué imagen mostrar a nuestra clase AvatarUtils.
            int avatarRes = AvatarUtils.getAvatarResource(comment.getUserName());
            userImage.setImageResource(avatarRes);
        }
    }
}