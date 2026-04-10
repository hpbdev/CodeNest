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
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.tfg_hija.activities.MainActivity;
import com.example.tfg_hija.R;
import com.example.tfg_hija.adapters.FriendsAdapter;
import com.example.tfg_hija.models.Friend;

import java.util.ArrayList;
import java.util.List;

public class FriendsFragment extends Fragment {

    // UI
    private Button btnTabFriends, btnTabRequests;
    private EditText searchInput;
    private RecyclerView friendsRecyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout emptyStateFriends, emptyStateRequests;

    // Data
    private FriendsAdapter friendsAdapter;
    private List<Friend> allFriends;
    private List<Friend> allRequests;
    private List<Friend> currentList;

    private boolean showFriends = true;

    public FriendsFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_friends, container, false);
        initializeViews(view);
        setupExampleData();
        setupRecyclerView();
        setupListeners();
        switchToFriendsList(); // Carga inicial
        return view;
    }

    private void initializeViews(View view) {
        btnTabFriends = view.findViewById(R.id.btn_tab_friends);
        btnTabRequests = view.findViewById(R.id.btn_tab_requests);
        searchInput = view.findViewById(R.id.search_input);
        friendsRecyclerView = view.findViewById(R.id.friends_recycler_view);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh);
        emptyStateFriends = view.findViewById(R.id.empty_state_friends);
        emptyStateRequests = view.findViewById(R.id.empty_state_requests);
    }

    private void setupExampleData() {
        allFriends = new ArrayList<>();
        // Asumiendo que Friend tiene constructor (type, name, title)
        allFriends.add(new Friend(Friend.TYPE_FRIEND, "Profe María", "Jefa de Estudios"));
        allFriends.add(new Friend(Friend.TYPE_FRIEND, "Juan Pérez", "Profesor de Android"));
        allFriends.add(new Friend(Friend.TYPE_FRIEND, "Soporte TIC", "Administrador"));

        allRequests = new ArrayList<>();
        allRequests.add(new Friend(Friend.TYPE_REQUEST, "Alumno Nuevo", "1º DAM"));
        allRequests.add(new Friend(Friend.TYPE_REQUEST, "Carlos López", "Profesor de FOL"));

        currentList = new ArrayList<>(allFriends);
    }

    private void setupRecyclerView() {
        friendsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        friendsAdapter = new FriendsAdapter(currentList, getContext());

        // CONFIGURACIÓN DE LOS CLICS
        friendsAdapter.setOnFriendClickListener(new FriendsAdapter.OnFriendClickListener() {
            @Override
            public void onFriendClick(Friend friend) {
                // --- AQUÍ CONECTAMOS CON PROFILEFRAGMENT ---
                if (getActivity() instanceof MainActivity) {
                    // Usamos el método que tú creaste
                    ProfileFragment profileFragment = ProfileFragment.newInstance(friend);
                    ((MainActivity) getActivity()).loadFragment(profileFragment);

                    // Opcional: Cambiar título de la Toolbar
                    ((MainActivity) getActivity()).setToolbarTitle("Perfil de " + friend.getName());
                }
            }

            @Override
            public void onAcceptClick(Friend friend) {
                allRequests.remove(friend);
                friend.setType(Friend.TYPE_FRIEND);
                allFriends.add(friend);
                Toast.makeText(getContext(), friend.getName() + " aceptado", Toast.LENGTH_SHORT).show();
                if (!showFriends) switchToRequestsList();
            }

            @Override
            public void onRejectClick(Friend friend) {
                allRequests.remove(friend);
                Toast.makeText(getContext(), "Solicitud rechazada", Toast.LENGTH_SHORT).show();
                if (!showFriends) switchToRequestsList();
            }

            @Override
            public void onRemoveClick(Friend friend) {
                allFriends.remove(friend);
                Toast.makeText(getContext(), "Eliminado", Toast.LENGTH_SHORT).show();
                if (showFriends) switchToFriendsList();
            }
        });

        friendsRecyclerView.setAdapter(friendsAdapter);
    }

    // --- MÉTODOS DE FILTRADO Y PESTAÑAS (Igual que antes) ---
    private void setupListeners() {
        btnTabFriends.setOnClickListener(v -> { showFriends = true; updateTabsUI(); switchToFriendsList(); });
        btnTabRequests.setOnClickListener(v -> { showFriends = false; updateTabsUI(); switchToRequestsList(); });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterFriends(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        swipeRefreshLayout.setOnRefreshListener(() -> swipeRefreshLayout.setRefreshing(false));
    }

    private void updateTabsUI() {
        if (showFriends) {
            btnTabFriends.setTextColor(getResources().getColor(R.color.colorPrimary));
            btnTabFriends.setTypeface(null, android.graphics.Typeface.BOLD);
            btnTabRequests.setTextColor(getResources().getColor(android.R.color.darker_gray));
            btnTabRequests.setTypeface(null, android.graphics.Typeface.NORMAL);
        } else {
            btnTabRequests.setTextColor(getResources().getColor(R.color.colorPrimary));
            btnTabRequests.setTypeface(null, android.graphics.Typeface.BOLD);
            btnTabFriends.setTextColor(getResources().getColor(android.R.color.darker_gray));
            btnTabFriends.setTypeface(null, android.graphics.Typeface.NORMAL);
        }
    }

    private void switchToFriendsList() {
        currentList = new ArrayList<>(allFriends);
        friendsAdapter.updateFriends(currentList);
        if (searchInput.getText().length() > 0) filterFriends(searchInput.getText().toString());
        updateEmptyState();
    }

    private void switchToRequestsList() {
        currentList = new ArrayList<>(allRequests);
        friendsAdapter.updateFriends(currentList);
        if (searchInput.getText().length() > 0) filterFriends(searchInput.getText().toString());
        updateEmptyState();
    }

    private void filterFriends(String query) {
        List<Friend> filteredList = new ArrayList<>();
        List<Friend> sourceList = showFriends ? allFriends : allRequests;
        if (query.isEmpty()) { filteredList.addAll(sourceList); }
        else {
            for (Friend f : sourceList) {
                if (f.getName().toLowerCase().contains(query.toLowerCase()) ||
                        f.getTitle().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(f);
                }
            }
        }
        friendsAdapter.updateFriends(filteredList);
    }

    private void updateEmptyState() {
        if (friendsAdapter.getItemCount() == 0) {
            friendsRecyclerView.setVisibility(View.GONE);
            if (showFriends) { emptyStateFriends.setVisibility(View.VISIBLE); emptyStateRequests.setVisibility(View.GONE); }
            else { emptyStateRequests.setVisibility(View.VISIBLE); emptyStateFriends.setVisibility(View.GONE); }
        } else {
            friendsRecyclerView.setVisibility(View.VISIBLE);
            emptyStateFriends.setVisibility(View.GONE);
            emptyStateRequests.setVisibility(View.GONE);
        }
    }
}