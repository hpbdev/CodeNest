package com.example.tfg_hija.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.core.content.ContextCompat;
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

public class DiscussionsFragment extends Fragment {

    private RecyclerView recyclerView;
    private FeedAdapter adapter;
    private List<FeedItem> allItems = new ArrayList<>();
    private List<FeedItem> discussionsList = new ArrayList<>();
    private EditText searchInput;
    private SwipeRefreshLayout swipeRefreshLayout;
    private android.widget.Button btnSort;
    private boolean isAscending = true;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflamos la vista principal
        View view = inflater.inflate(R.layout.fragment_discussions, container, false);

        // Inicializamos las vistas (IDs del XML)
        recyclerView = view.findViewById(R.id.recycler_view_discussions);
        searchInput = view.findViewById(R.id.et_search);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh);
        btnSort = view.findViewById(R.id.btn_filter_sort);

        // LÓGICA DE LAS PESTAÑAS (Discusiones Activo)
        android.widget.Button btnToggleDiscussions = view.findViewById(R.id.btn_toggle_discussions);
        android.widget.Button btnToggleGuides = view.findViewById(R.id.btn_toggle_guides);

        if (btnToggleDiscussions != null && btnToggleGuides != null) {
            // Estilo activo para Discusiones
            btnToggleDiscussions.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorPrimary));
            btnToggleDiscussions.setTypeface(null, android.graphics.Typeface.BOLD);

            // Estilo inactivo para Guías
            btnToggleGuides.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray));
            btnToggleGuides.setTypeface(null, android.graphics.Typeface.NORMAL);

            // Al clicar en "Guías", cambiamos de pestaña en el menú inferior
            btnToggleGuides.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).getBottomNavigationView().setSelectedItemId(R.id.nav_guides);
                }
            });
        }

        //Cargamos los datos iniciales y configuramos el listado
        loadData();
        setupRecyclerView();

        // LÓGICA DEL BUSCADOR (Filtro en tiempo real)
        if (searchInput != null) {
            searchInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filter(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        // LÓGICA DEL BOTÓN ORDENAR (Sincronizada con Guías)
        if (btnSort != null) {
            btnSort.setOnClickListener(v -> {
                isAscending = !isAscending;
                java.util.Collections.sort(discussionsList, (a, b) ->
                        isAscending ? Integer.compare(a.id, b.id) : Integer.compare(b.id, a.id));

                adapter.notifyDataSetChanged();
                btnSort.setText(isAscending ? "FECHA (ASC)" : "FECHA (DESC)");
            });
        }

        // LÓGICA DEL REFRESCAR (Swipe to Refresh)
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(() -> {
                loadData(); // Recarga de la DB

                // Mantenemos el orden elegido por el usuario al refrescar
                java.util.Collections.sort(discussionsList, (a, b) ->
                        isAscending ? Integer.compare(a.id, b.id) : Integer.compare(b.id, a.id));

                adapter.updateItems(discussionsList);
                swipeRefreshLayout.setRefreshing(false);
            });
        }

        // UN SOLO RETURN AL FINAL
        return view;
    }

    private void loadData() {
        AppDatabase db = AppDatabase.getInstance(getContext());
        List<FeedItem> dbItems = db.feedDao().getAllItems();
        allItems.clear();
        discussionsList.clear();
        if (dbItems != null) {
            for (FeedItem item : dbItems) {
                if (item.getType() == FeedItem.TYPE_DISCUSSION) {
                    discussionsList.add(item);
                    allItems.add(item);
                }
            }
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FeedAdapter(discussionsList, getContext(), new FeedAdapter.OnItemClickListener() {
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
                int pos = discussionsList.indexOf(item);
                if (pos != -1) adapter.notifyItemChanged(pos);
            }
            @Override
            public void onLikeClick(FeedItem item) {
                item.setLiked(!item.isLiked());
                item.setLikes(item.getLikes() + (item.isLiked() ? 1 : -1));
                AppDatabase.getInstance(getContext()).feedDao().updateItem(item);
                int pos = discussionsList.indexOf(item);
                if (pos != -1) adapter.notifyItemChanged(pos);
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void filter(String query) {
        List<FeedItem> filtered = new ArrayList<>();
        for (FeedItem item : allItems) {
            if (item.getTitle().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(item);
            }
        }
        discussionsList.clear();
        discussionsList.addAll(filtered);
        adapter.updateItems(discussionsList);
    }
}