package com.example.tfg_hija.fragments; // Asegúrate de que el paquete sea correcto

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.tfg_hija.activities.MainActivity;
import com.example.tfg_hija.R;
import com.example.tfg_hija.adapters.FeedAdapter;
import com.example.tfg_hija.database.AppDatabase;
import com.example.tfg_hija.models.FeedItem;

import java.util.ArrayList;
import java.util.List;

public class HomeFeedFragment extends Fragment {

    private RecyclerView recyclerView;
    private FeedAdapter adapter;
    private List<FeedItem> recommendedItems = new ArrayList<>();
    private SwipeRefreshLayout swipeRefreshLayout;

    // NUEVO: Variable para el contador de biblioteca
    private TextView tvStatSaved;

    public HomeFeedFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_home);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_home);

        // NUEVO: Vinculamos el texto de la Biblioteca
        tvStatSaved = view.findViewById(R.id.tv_stat_saved);

        loadData();
        setupRecyclerView();
        setupListeners();

        // NUEVO: Actualizamos el contador al entrar
        updateLibraryStat();

        return view;
    }

    // Añádelo justo después del cierre del método onCreateView
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvGreeting = view.findViewById(R.id.tv_greeting);

        // Recuperamos el nombre del usuario logueado
        android.content.SharedPreferences prefs = requireActivity().getSharedPreferences(MainActivity.PREFS_NAME, android.content.Context.MODE_PRIVATE);

        // Leemos el nombre. Recuerda que la clave debe ser "username" (músculas/mayúsculas importan)
        String nombre = prefs.getString("username", "Usuario");

        if (tvGreeting != null) {
            tvGreeting.setText("¡Hola, " + nombre + "! 👋");
        }
    }

    private void loadData() {
        AppDatabase db = AppDatabase.getInstance(getContext());
        List<FeedItem> dbItems = db.feedDao().getAllItems();
        recommendedItems.clear();
        if (dbItems != null) {
            recommendedItems.addAll(dbItems);
        }
    }

    // NUEVO: Método que consulta la BD y actualiza el número
    private void updateLibraryStat() {
        if (tvStatSaved != null && getContext() != null) {
            int savedCount = AppDatabase.getInstance(getContext()).feedDao().getSavedCount();
            tvStatSaved.setText(String.valueOf(savedCount));
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FeedAdapter(recommendedItems, getContext(), new FeedAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(FeedItem item) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).loadFragment(PostDetailFragment.newInstance(item));
                }
            }

            @Override public void onShareClick(FeedItem item) {}

            @Override
            public void onSaveClick(FeedItem item) {
                item.setSaved(!item.isSaved());
                AppDatabase.getInstance(getContext()).feedDao().updateItem(item);

                int position = recommendedItems.indexOf(item);
                if (position != -1) adapter.notifyItemChanged(position);

                // NUEVO: Actualizamos el número de arriba inmediatamente
                updateLibraryStat();
            }

            @Override
            public void onLikeClick(FeedItem item) {
                boolean isLiked = !item.isLiked();
                item.setLiked(isLiked);
                item.setLikes(item.getLikes() + (isLiked ? 1 : -1));

                AppDatabase.getInstance(getContext()).feedDao().updateItem(item);
                int position = recommendedItems.indexOf(item);
                if (position != -1) adapter.notifyItemChanged(position);
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(() -> {
                loadData();
                adapter.updateItems(recommendedItems);
                updateLibraryStat(); // También lo actualizamos si refrescamos tirando hacia abajo
                swipeRefreshLayout.setRefreshing(false);
            });
        }
    }
}