package com.example.tfg_hija.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tfg_hija.activities.MainActivity;
import com.example.tfg_hija.R;
import com.example.tfg_hija.adapters.BadgeAdapter;
import com.example.tfg_hija.database.AppDatabase;
import com.example.tfg_hija.models.Badge;
import com.example.tfg_hija.models.FeedItem;
import com.example.tfg_hija.models.Friend;
import com.example.tfg_hija.utils.AvatarUtils; // Nuestra utilidad

import java.util.ArrayList;
import java.util.List;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvRole, tvBio, tvNoDiscussions, tvNoGuides;
    private TextView tvLevel, tvStreak, tvSavedCount, tvInterest;
    private ImageView ivProfileImage;
    private Button btnLogout;
    private RecyclerView recyclerViewBadges;
    private FrameLayout containerLastDiscussion, containerLastGuide;

    public ProfileFragment() { }

    public static ProfileFragment newInstance(Friend friend) {
        ProfileFragment fragment = new ProfileFragment();
        Bundle args = new Bundle();
        args.putString("user_name", friend.getName());
        args.putString("user_title", friend.getTitle());
        args.putBoolean("is_friend_profile", true);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initializeViews(view);
        setupUserData();
        setupBadges();

        return view;
    }

    private void initializeViews(View view) {
        tvName = view.findViewById(R.id.tv_profile_name);
        tvRole = view.findViewById(R.id.tv_profile_email);
        tvBio = view.findViewById(R.id.tv_bio);
        btnLogout = view.findViewById(R.id.btn_logout);
        ivProfileImage = view.findViewById(R.id.iv_profile_image);
        tvLevel = view.findViewById(R.id.tv_profile_level);
        tvStreak = view.findViewById(R.id.tv_profile_streak);
        tvSavedCount = view.findViewById(R.id.tv_profile_saved_count);
        tvInterest = view.findViewById(R.id.tv_profile_interest);

        recyclerViewBadges = view.findViewById(R.id.recycler_view_badges);
        recyclerViewBadges.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        containerLastDiscussion = view.findViewById(R.id.container_last_discussion);
        containerLastGuide = view.findViewById(R.id.container_last_guide);
        tvNoDiscussions = view.findViewById(R.id.tv_no_discussions);
        tvNoGuides = view.findViewById(R.id.tv_no_guides);
    }

    private void setupUserData() {
        Bundle args = getArguments();
        String currentUserName = "";

        // Verificamos si estamos viendo nuestro perfil o el de un amigo
        if (args != null && args.getBoolean("is_friend_profile", false)) {
            currentUserName = args.getString("user_name");
            String title = args.getString("user_title");

            tvName.setText(currentUserName);
            tvRole.setText(title);
            tvBio.setText("Miembro de la comunidad EduDAM.");

            if (btnLogout != null) btnLogout.setVisibility(View.GONE); // No puedes cerrar sesión si estás viendo el perfil de otro
        } else {
            // Leemos SharedPreferences para sacar nuestros propios datos
            SharedPreferences prefs = getActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
            currentUserName = prefs.getString("username", "Usuario");
            String role = prefs.getString("role", "Estudiante");

            tvName.setText(currentUserName);
            tvRole.setText(role.equals("teacher") ? "Profesor Admin" : "Alumno de DAM");
            tvBio.setText("Apasionado de la programación. Siempre aprendiendo.");

            if (btnLogout != null) {
                btnLogout.setVisibility(View.VISIBLE);
                btnLogout.setOnClickListener(v -> {
                    prefs.edit().clear().apply(); // Borramos la sesión
                    if (getActivity() instanceof MainActivity) ((MainActivity) getActivity()).goToLogin();
                });
            }
        }

        loadUserActivity(currentUserName);
        setupGamification(currentUserName);

        // Una sola línea de código para cargar la imagen
        if (ivProfileImage != null) {
            ivProfileImage.setImageResource(AvatarUtils.getAvatarResource(currentUserName));
        }
    }

    /**
     * DATOS SIMULADOS
     * Esto está "hardcodeado" (escrito a mano) puramente para
     * tener una interfaz rica durante la presentación del TFG.
     * En un proyecto real, estos datos se traerían del servidor (Backend) mediante una API REST en formato JSON.
     */
    private void setupGamification(String userName) {
        if (tvLevel == null) return;

        if (userName.equals("Profe María")) {
            tvLevel.setText("45");
            tvStreak.setText("🔥 120");
            tvInterest.setText("Docker");
            tvSavedCount.setText("34");
        } else if (userName.equals("Juan Pérez")) {
            tvLevel.setText("22");
            tvStreak.setText("🔥 15");
            tvInterest.setText("Android");
            tvSavedCount.setText("8");
        } else if (userName.equals("Alumno Curioso")) {
            tvLevel.setText("5");
            tvStreak.setText("🔥 3");
            tvInterest.setText("Java");
            tvSavedCount.setText("2");
        } else if (userName.equals("Profesor Admin")) {
            tvLevel.setText("56");
            tvStreak.setText("🔥 230");
            tvInterest.setText("Python");
            tvSavedCount.setText("90");
        } else {
            tvLevel.setText("1");
            tvStreak.setText("🔥 1");
            tvInterest.setText("MySQL");
            tvSavedCount.setText("0");
        }
    }

    private void setupBadges() {
        List<Badge> badges = new ArrayList<>();
        badges.add(new Badge("Java Novice", R.drawable.ic_book_badge));
        badges.add(new Badge("Comentador", R.drawable.ic_forum));
        badges.add(new Badge("Helper", R.drawable.ic_check));
        recyclerViewBadges.setAdapter(new BadgeAdapter(badges));
    }

    private void loadUserActivity(String userName) {
        AppDatabase db = AppDatabase.getInstance(getContext());
        List<FeedItem> allItems = db.feedDao().getAllItems();

        if (allItems != null) {
            // Ordenamos para que las más recientes salgan primero
            java.util.Collections.sort(allItems, (a, b) -> Integer.compare(b.getId(), a.getId()));
        } else {
            allItems = new ArrayList<>();
        }

        FeedItem lastDiscussion = null;
        FeedItem lastGuide = null;

        for (FeedItem item : allItems) {
            if (item.getAuthor() != null && item.getAuthor().equalsIgnoreCase(userName)) {
                if (lastDiscussion == null && item.getType() == FeedItem.TYPE_DISCUSSION) {
                    lastDiscussion = item;
                }
                if (lastGuide == null && item.getType() == FeedItem.TYPE_GUIDE) {
                    lastGuide = item;
                }
            }
            if (lastDiscussion != null && lastGuide != null) break;
        }

        if (lastDiscussion != null) {
            addCardToContainer(containerLastDiscussion, lastDiscussion);
            tvNoDiscussions.setVisibility(View.GONE);
        } else {
            containerLastDiscussion.removeAllViews();
            tvNoDiscussions.setVisibility(View.VISIBLE);
        }

        if (lastGuide != null) {
            addCardToContainer(containerLastGuide, lastGuide);
            tvNoGuides.setVisibility(View.GONE);
        } else {
            containerLastGuide.removeAllViews();
            tvNoGuides.setVisibility(View.VISIBLE);
        }
    }

    private void addCardToContainer(FrameLayout container, FeedItem item) {
        container.removeAllViews();
        // Reutilizamos el diseño XML de una publicación normal para mantener coherencia visual
        View cardView = LayoutInflater.from(getContext()).inflate(R.layout.item_feed, container, false);

        TextView title = cardView.findViewById(R.id.tv_post_title);
        TextView content = cardView.findViewById(R.id.tv_post_content);
        TextView tag = cardView.findViewById(R.id.tv_main_tag);
        TextView author = cardView.findViewById(R.id.tv_author_name);
        TextView likes = cardView.findViewById(R.id.tv_likes_count);

        ImageView btnLike = cardView.findViewById(R.id.btn_like);
        ImageView btnSave = cardView.findViewById(R.id.btn_save);

        title.setText(item.getTitle());
        content.setText(item.getContent());
        if (author != null) author.setText("Por: " + item.getAuthor());
        if (likes != null) likes.setText(String.valueOf(item.getLikes()));

        String tagName = (item.getTag() != null) ? item.getTag() : "GENERAL";

        if (item.getType() == FeedItem.TYPE_GUIDE) {
            tag.setText("GUÍA • " + tagName);
            tag.setTextColor(androidx.core.content.ContextCompat.getColor(getContext(), android.R.color.holo_orange_dark));
        } else {
            tag.setText("DEBATE • " + tagName);
            tag.setTextColor(androidx.core.content.ContextCompat.getColor(getContext(), R.color.colorPrimary));
        }

        int colorAzul = androidx.core.content.ContextCompat.getColor(getContext(), R.color.colorPrimary);
        int colorGris = androidx.core.content.ContextCompat.getColor(getContext(), android.R.color.darker_gray);

        btnLike.setImageResource(item.isLiked() ? R.drawable.ic_like_filled : R.drawable.ic_like_outline);
        btnLike.setColorFilter(item.isLiked() ? colorAzul : colorGris);

        btnSave.setImageResource(item.isSaved() ? R.drawable.ic_bookmark_filled : R.drawable.ic_bookmark_outline);
        btnSave.setColorFilter(item.isSaved() ? colorAzul : colorGris);

        cardView.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).loadFragment(PostDetailFragment.newInstance(item));
            }
        });

        container.addView(cardView);
    }
}