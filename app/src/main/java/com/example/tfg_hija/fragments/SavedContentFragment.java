package com.example.tfg_hija.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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

public class SavedContentFragment extends Fragment {

    private static final String ARG_CONTENT_TYPE = "content_type";
    private int contentType; // TYPE_GUIDE o TYPE_DISCUSSION

    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private EditText searchInput;
    private TextView tvSavedCount, tvEmptyTitle;
    private LinearLayout emptyState;
    private Button btnExplore;

    private FeedAdapter adapter;
    private List<FeedItem> allSavedItems = new ArrayList<>();
    private List<FeedItem> displayedItems = new ArrayList<>();

    public SavedContentFragment() { }

    // Este método es la magia que nos permite usar el mismo Fragment para dos cosas
    public static SavedContentFragment newInstance(int contentType) {
        SavedContentFragment fragment = new SavedContentFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_CONTENT_TYPE, contentType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            contentType = getArguments().getInt(ARG_CONTENT_TYPE, FeedItem.TYPE_GUIDE);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_saved_content, container, false);

        initializeViews(view);
        loadDataFromDB();
        setupRecyclerView();
        setupListeners();
        updateUI();

        return view;
    }

    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_view_saved);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_saved);
        searchInput = view.findViewById(R.id.et_search_saved);
        tvSavedCount = view.findViewById(R.id.tv_saved_count);
        tvEmptyTitle = view.findViewById(R.id.tv_empty_title);
        emptyState = view.findViewById(R.id.empty_state);
        btnExplore = view.findViewById(R.id.btn_explore);

        if (contentType == FeedItem.TYPE_GUIDE) {
            tvEmptyTitle.setText("No hay guías guardadas");
            btnExplore.setText("Explorar Guías");
        } else {
            tvEmptyTitle.setText("No hay discusiones guardadas");
            btnExplore.setText("Explorar Discusiones");
        }
    }

    private void loadDataFromDB() {
        allSavedItems.clear();
        List<FeedItem> dbItems = AppDatabase.getInstance(getContext()).feedDao().getAllItems();

        if (dbItems != null) {
            for (FeedItem item : dbItems) {
                if (item.getType() == contentType && item.isSaved()) {
                    allSavedItems.add(item);
                }
            }
        }
        displayedItems.clear();
        displayedItems.addAll(allSavedItems);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FeedAdapter(displayedItems, getContext(), new FeedAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(FeedItem item) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).loadFragment(PostDetailFragment.newInstance(item));
                }
            }

            @Override public void onShareClick(FeedItem item) {}

            @Override
            public void onSaveClick(FeedItem item) {
                // Como estamos en "Guardados", si le da al botón, lo quita de la lista
                item.setSaved(false);
                AppDatabase.getInstance(getContext()).feedDao().updateItem(item);

                allSavedItems.remove(item);
                displayedItems.remove(item);
                adapter.notifyDataSetChanged();
                updateUI();
                Toast.makeText(getContext(), "Eliminado de guardados", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onLikeClick(FeedItem item) {
                item.setLiked(!item.isLiked());
                item.setLikes(item.getLikes() + (item.isLiked() ? 1 : -1));
                AppDatabase.getInstance(getContext()).feedDao().updateItem(item);
                adapter.notifyDataSetChanged();
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        swipeRefreshLayout.setOnRefreshListener(() -> {
            loadDataFromDB();
            filterList(searchInput.getText().toString());
            swipeRefreshLayout.setRefreshing(false);
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnExplore.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                if (contentType == FeedItem.TYPE_GUIDE) {
                    ((MainActivity) getActivity()).loadFragment(new GuidesFragment());
                    ((MainActivity) getActivity()).setToolbarTitle("Guías");
                    ((MainActivity) getActivity()).getBottomNavigationView().setSelectedItemId(R.id.nav_guides);
                } else {
                    ((MainActivity) getActivity()).loadFragment(new DiscussionsFragment());
                    ((MainActivity) getActivity()).setToolbarTitle("Discusiones");
                    ((MainActivity) getActivity()).getBottomNavigationView().setSelectedItemId(R.id.nav_discussions);
                }
            }
        });
    }

    private void filterList(String query) {
        displayedItems.clear();
        for (FeedItem item : allSavedItems) {
            if (item.getTitle().toLowerCase().contains(query.toLowerCase())) {
                displayedItems.add(item);
            }
        }
        adapter.updateItems(displayedItems);
        updateUI();
    }

    private void updateUI() {
        int count = displayedItems.size();
        String typeStr = (contentType == FeedItem.TYPE_GUIDE) ? "guía" : "discusión";
        String plural = (count != 1) ? (contentType == FeedItem.TYPE_GUIDE ? "s" : "es") : "";

        tvSavedCount.setText(count + " " + typeStr + plural + " guardada" + (count != 1 ? "s" : ""));

        if (displayedItems.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
    }

    // Método para que MainActivity sepa qué tipo estamos viendo y marque el menú
    public int getContentType() {
        // Leemos directamente de los argumentos en lugar de esperar al onCreate()
        if (getArguments() != null) {
            return getArguments().getInt(ARG_CONTENT_TYPE, FeedItem.TYPE_DISCUSSION);
        }
        return contentType;
    }
}