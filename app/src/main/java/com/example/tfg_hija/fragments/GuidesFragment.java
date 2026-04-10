package com.example.tfg_hija.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
import java.util.Collections;
import java.util.List;

public class GuidesFragment extends Fragment {

    private RecyclerView recyclerView;
    private FeedAdapter adapter;
    private List<FeedItem> allItems = new ArrayList<>();
    private List<FeedItem> guidesList = new ArrayList<>();
    private Button btnSort;
    private boolean isAscending = true;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Cambia el nombre del layout si tu XML de guías se llama diferente
        View view = inflater.inflate(R.layout.fragment_guides, container, false);

        // Usamos los IDs terminados en _guides según tu XML
        recyclerView = view.findViewById(R.id.recycler_view_guides);
        EditText searchInputGuides = view.findViewById(R.id.et_search_guides);
        SwipeRefreshLayout swipeGuides = view.findViewById(R.id.swipe_refresh_guides);
        btnSort = view.findViewById(R.id.btn_filter_sort_guides);

        // --- LÓGICA DE LAS PESTAÑAS (Guías Activo) ---
        android.widget.Button btnToggleDiscussions = view.findViewById(R.id.btn_toggle_discussions);
        android.widget.Button btnToggleGuides = view.findViewById(R.id.btn_toggle_guides);

        if (btnToggleDiscussions != null && btnToggleGuides != null) {
            // 1. Pintamos Guías como ACTIVO y Discusiones como INACTIVO (Código moderno sin tachar)
            btnToggleGuides.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorPrimary));
            btnToggleGuides.setTypeface(null, android.graphics.Typeface.BOLD);

            btnToggleDiscussions.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray));
            btnToggleDiscussions.setTypeface(null, android.graphics.Typeface.NORMAL);

            // 2. Si pulsa en "Discusiones", le decimos al MainActivity que cambie a Discusiones
            btnToggleDiscussions.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).getBottomNavigationView().setSelectedItemId(R.id.nav_discussions);
                }
            });
        }
        // ---------------------------------------------------

        loadData();
        setupRecyclerView();

        if (btnSort != null) {
            btnSort.setOnClickListener(v -> {
                isAscending = !isAscending;
                java.util.Collections.sort(guidesList, (a, b) -> isAscending ? Integer.compare(a.id, b.id) : Integer.compare(b.id, a.id));
                adapter.notifyDataSetChanged();
                btnSort.setText(isAscending ? "FECHA (ASC)" : "FECHA (DESC)");
            });
        }

        if (searchInputGuides != null) {
            searchInputGuides.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filter(s.toString());
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        if (swipeGuides != null) {
            swipeGuides.setOnRefreshListener(() -> {
                loadData();
                adapter.updateItems(guidesList);
                swipeGuides.setRefreshing(false);
            });
        }

        return view;
    }

    private void loadData() {
        List<FeedItem> dbItems = AppDatabase.getInstance(getContext()).feedDao().getAllItems();
        guidesList.clear();
        allItems.clear();
        if (dbItems != null) {
            for (FeedItem item : dbItems) {
                if (item.getType() == FeedItem.TYPE_GUIDE) {
                    guidesList.add(item);
                    allItems.add(item);
                }
            }
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FeedAdapter(guidesList, getContext(), new FeedAdapter.OnItemClickListener() {
            @Override public void onItemClick(FeedItem item) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).loadFragment(PostDetailFragment.newInstance(item));
                }
            }
            @Override public void onShareClick(FeedItem item) {}
            @Override public void onSaveClick(FeedItem item) {
                item.setSaved(!item.isSaved());
                AppDatabase.getInstance(getContext()).feedDao().updateItem(item);
                int pos = guidesList.indexOf(item);
                if (pos != -1) adapter.notifyItemChanged(pos);
            }
            @Override public void onLikeClick(FeedItem item) {
                item.setLiked(!item.isLiked());
                item.setLikes(item.getLikes() + (item.isLiked() ? 1 : -1));
                AppDatabase.getInstance(getContext()).feedDao().updateItem(item);
                int pos = guidesList.indexOf(item);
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
        guidesList.clear();
        guidesList.addAll(filtered);
        adapter.updateItems(guidesList);
    }
}