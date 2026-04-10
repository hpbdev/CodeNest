package com.example.tfg_hija.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tfg_hija.R;
import com.example.tfg_hija.adapters.CommentAdapter;
import com.example.tfg_hija.database.AppDatabase;
import com.example.tfg_hija.models.Comment;
import com.example.tfg_hija.models.FeedItem;
import com.example.tfg_hija.models.PostContentItem;
import com.example.tfg_hija.utils.AvatarUtils; // Nuestra clase salvavidas
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PostDetailFragment extends Fragment {

    // Vistas de la interfaz
    private ImageView userImage;
    private TextView userName, postTitle, postDate;
    private LinearLayout contentContainer;
    private TextView tvLikes, tvViews, tvCommentsCount;
    private ImageView btnLike, btnSave, btnShare;
    private MaterialCardView tagsCard;
    private TextView tagsTitle;
    private LinearLayout tagsContainer;
    private RecyclerView commentsRecyclerView;
    private EditText etComment;
    private Button btnSendComment;

    private CommentAdapter commentAdapter;
    private FeedItem post;
    private List<PostContentItem> postContent;
    private List<String> postTags;
    private List<Comment> comments;
    private boolean tagsExpanded = false;

    /**
     * PATRÓN FACTORY METHOD (newInstance)
     * ¿Por qué no usamos un constructor con parámetros como PostDetailFragment(item)?
     * Porque Android destruye y recrea los Fragments al girar la pantalla o por falta de memoria.
     * Si usamos un constructor, esos datos se pierden. Usando un Bundle (una "mochila" de datos),
     * Android los guarda y los restaura automáticamente. ¡Dato clave para el TFG!
     */
    public static PostDetailFragment newInstance(FeedItem feedItem) {
        PostDetailFragment fragment = new PostDetailFragment();
        Bundle args = new Bundle();
        args.putInt("post_id", feedItem.getId()); // Guardamos el ID en la mochila
        fragment.setArguments(args);
        return fragment;
    }

    /**
     *CICLO DE VIDA: onCreateView
     * Aquí es donde el Fragment "dibuja" su interfaz visual inflando el XML.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_post_detail, container, false);

        initializeViews(view);
        loadPostData();
        generateStructuredContent();
        setupContent();
        setupTags();
        setupComments();
        setupListeners();

        return view;
    }

    private void initializeViews(View view) {
        userImage = view.findViewById(R.id.user_image);
        userName = view.findViewById(R.id.user_name);
        postTitle = view.findViewById(R.id.post_title);
        postDate = view.findViewById(R.id.post_date);
        contentContainer = view.findViewById(R.id.content_container);
        tvLikes = view.findViewById(R.id.tv_likes);
        tvViews = view.findViewById(R.id.tv_views);
        tvCommentsCount = view.findViewById(R.id.comments_title);
        btnLike = view.findViewById(R.id.btn_like);
        btnSave = view.findViewById(R.id.btn_save);
        btnShare = view.findViewById(R.id.btn_share);
        tagsCard = view.findViewById(R.id.tags_card);
        tagsTitle = view.findViewById(R.id.tags_title);
        tagsContainer = view.findViewById(R.id.tags_container);
        commentsRecyclerView = view.findViewById(R.id.comments_recycler_view);
        etComment = view.findViewById(R.id.et_comment);
        btnSendComment = view.findViewById(R.id.btn_send_comment);
    }

    private void loadPostData() {
        // Recuperamos la "mochila" con los datos
        Bundle args = getArguments();
        if (args != null) {
            int postId = args.getInt("post_id");
            // Consultamos a Room usando el ID recuperado
            post = AppDatabase.getInstance(getContext()).feedDao().getItemById(postId);
        }

        if (post == null) {
            post = new FeedItem(FeedItem.TYPE_GUIDE, "Error", "No se pudo cargar el post", "Error", 0, 0, "System");
        }

        postTags = Arrays.asList(post.getTag(), "Educación", "DAM");
        postContent = new ArrayList<>();
        comments = new ArrayList<>();

        if (post.getType() == FeedItem.TYPE_DISCUSSION) {
            comments.add(new Comment("Juan Pérez", "avatar_alumno", "¡Me pasaba lo mismo! Lo solucioné revisando Room.", 5, "Hace 2h"));
            comments.add(new Comment("Profe María", "avatar_maria", "Recordad que es vital limpiar el proyecto.", 12, "Hace 1h"));
            comments.add(new Comment("Alumno Curioso", "avatar_alumno1", "¡Gracias! Con eso ya funciona.", 2, "Hace 15 min"));
        }
    }

    private void generateStructuredContent() {
        postContent.add(new PostContentItem(PostContentItem.TYPE_PARAGRAPH, post.getContent()));
    }

    private void setupContent() {
        userName.setText(post.getAuthor());
        postTitle.setText(post.getTitle());
        postDate.setText("Publicado recientemente");
        tvLikes.setText(String.valueOf(post.getLikes()));
        tvViews.setText(String.valueOf(post.getViews()));

        // 💡 LIMPIEZA DRY: Adiós al switch enorme. Una sola línea hace el trabajo.
        userImage.setImageResource(AvatarUtils.getAvatarResource(post.getAuthor()));

        updateButtonsUI();

        contentContainer.removeAllViews();
        displayContent();
    }

    private void updateButtonsUI() {
        int colorPrimary = getResources().getColor(R.color.colorPrimary);

        if (post.isLiked()) {
            btnLike.setImageResource(R.drawable.ic_like_filled);
            btnLike.setColorFilter(colorPrimary);
        } else {
            btnLike.setImageResource(R.drawable.ic_like_outline);
            btnLike.clearColorFilter();
        }

        if (post.isSaved()) {
            btnSave.setImageResource(R.drawable.ic_bookmark_filled);
            btnSave.setColorFilter(colorPrimary);
        } else {
            btnSave.setImageResource(R.drawable.ic_bookmark_outline);
            btnSave.clearColorFilter();
        }
    }

    private void displayContent() {
        for (PostContentItem item : postContent) {
            if (item.getType() == PostContentItem.TYPE_PARAGRAPH) {
                addParagraphView(item);
            }
        }
    }

    private void addParagraphView(PostContentItem item) {
        View paragraphView = LayoutInflater.from(getContext()).inflate(R.layout.item_paragraph, contentContainer, false);
        TextView tvParagraph = paragraphView.findViewById(R.id.tv_paragraph);
        tvParagraph.setText(item.getText());
        tvParagraph.setTextColor(android.graphics.Color.parseColor("#424242")); // Gris oscuro nítido
        contentContainer.addView(paragraphView);
    }

    private void setupTags() {
        tagsTitle.setText("Etiquetas (" + postTags.size() + ")");
        tagsContainer.removeAllViews();
        for (String tag : postTags) {
            View tagView = LayoutInflater.from(getContext()).inflate(R.layout.item_tag_small, tagsContainer, false);
            TextView tvTag = tagView.findViewById(R.id.tv_tag);
            tvTag.setText(tag);
            tagsContainer.addView(tagView);
        }
        tagsContainer.setVisibility(View.GONE);
    }

    private void setupComments() {
        if (post.getType() == FeedItem.TYPE_GUIDE) {
            tvCommentsCount.setVisibility(View.GONE);
            commentsRecyclerView.setVisibility(View.GONE);
            etComment.setVisibility(View.GONE);
            btnSendComment.setVisibility(View.GONE);
            return;
        }

        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        commentAdapter = new CommentAdapter(comments);
        commentsRecyclerView.setAdapter(commentAdapter);

        tvCommentsCount.setVisibility(View.VISIBLE);
        tvCommentsCount.setText(comments.isEmpty() ? "Sin comentarios" : "Comentarios (" + comments.size() + ")");
        tvCommentsCount.setTextColor(android.graphics.Color.parseColor("#212121"));
    }

    private void setupListeners() {
        btnLike.setOnClickListener(v -> {
            boolean isNowLiked = !post.isLiked();
            post.setLiked(isNowLiked);
            post.setLikes(isNowLiked ? post.getLikes() + 1 : post.getLikes() - 1);
            tvLikes.setText(String.valueOf(post.getLikes()));
            updateButtonsUI();
            AppDatabase.getInstance(getContext()).feedDao().updateItem(post);
        });

        btnSave.setOnClickListener(v -> {
            post.setSaved(!post.isSaved());
            updateButtonsUI();
            Toast.makeText(getContext(), post.isSaved() ? "Guardado en favoritos" : "Eliminado de favoritos", Toast.LENGTH_SHORT).show();
            AppDatabase.getInstance(getContext()).feedDao().updateItem(post);
        });

        tagsCard.setOnClickListener(v -> {
            tagsExpanded = !tagsExpanded;
            tagsContainer.setVisibility(tagsExpanded ? View.VISIBLE : View.GONE);
        });

        btnSendComment.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Funcionalidad de comentarios próximamente", Toast.LENGTH_SHORT).show();
            etComment.setText("");
        });
    }
}