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

import com.example.tfg_hija.R;
import com.example.tfg_hija.activities.MainActivity;
import com.example.tfg_hija.database.AppDatabase;
import com.example.tfg_hija.models.FeedItem;
import com.example.tfg_hija.models.GuideContentItem;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class NewDiscussionFragment extends Fragment {

    // Cambia TextInputEditText por EditText normal para mantener la coherencia
    private EditText editTextTitle, editTextContent, editTextMainTag, editTextTags;
    private LinearLayout contentContainer;
    private Button btnPublish;

    // Aunque en discusiones no solemos añadir párrafos extra, mantenemos la lista por si acaso
    private List<GuideContentItem> contentItems;

    public NewDiscussionFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_new_discussion, container, false);
        contentItems = new ArrayList<>();

        // --- VINCULACIÓN DE VISTAS ---
        editTextTitle = view.findViewById(R.id.edit_text_title);

        // Vinculamos con 'content'
        editTextContent = view.findViewById(R.id.edit_text_content);

        editTextMainTag = view.findViewById(R.id.edit_text_main_tag);
        editTextTags = view.findViewById(R.id.edit_text_tags); // Vinculamos tags también

        contentContainer = view.findViewById(R.id.content_container);
        btnPublish = view.findViewById(R.id.btn_publish);

        // Botón añadir imagen (opcional, si existe en el XML)
        ImageView btnAddImage = view.findViewById(R.id.btn_add_image);
        if (btnAddImage != null) {
            btnAddImage.setOnClickListener(v -> Toast.makeText(getContext(), "Añadir imagen (próximamente)", Toast.LENGTH_SHORT).show());
        }

        btnPublish.setOnClickListener(v -> publishDiscussion());

        return view;
    }

    private void publishDiscussion() {
        String title = editTextTitle.getText().toString().trim();
        String content = editTextContent.getText().toString().trim();
        String mainTag = editTextMainTag.getText().toString().trim();

        if (title.isEmpty() || content.isEmpty()) {
            Toast.makeText(getContext(), "Por favor, rellena título y contenido", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. LEEMOS EL AUTOR REAL DE LA SESIÓN (¡Adiós textos fijos!)
        android.content.SharedPreferences prefs = getActivity().getSharedPreferences("UserSession", android.content.Context.MODE_PRIVATE);
        String currentAuthor = prefs.getString("username", "Usuario EduDAM");

        // 2. CREAMOS LA DISCUSIÓN CON EL AUTOR DINÁMICO
        FeedItem newDiscussion = new FeedItem(
                FeedItem.TYPE_DISCUSSION,
                title,
                content,
                mainTag.isEmpty() ? "General" : mainTag, // Si dejan la etiqueta vacía, ponemos "General"
                0,
                0,
                currentAuthor
        );

        // 3. GUARDAMOS EN LA BASE DE DATOS
        AppDatabase.getInstance(getContext()).feedDao().insertItem(newDiscussion);

        // 4. SALIDA SEGURA: VOLVEMOS SIN CRASHEOS
        Toast.makeText(getContext(), "¡Discusión publicada!", Toast.LENGTH_SHORT).show();

        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.loadFragment(new DiscussionsFragment());
            mainActivity.setToolbarTitle("Discusiones");
            mainActivity.getBottomNavigationView().setVisibility(android.view.View.VISIBLE);
            mainActivity.getBottomNavigationView().setSelectedItemId(R.id.nav_discussions);
        }
    }
}