package com.example.tfg_hija.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.google.android.material.textfield.TextInputEditText;
import com.example.tfg_hija.activities.MainActivity; // Necesario para la navegación
import com.example.tfg_hija.R;
import com.example.tfg_hija.models.GuideContentItem;
import com.example.tfg_hija.models.FeedItem;
import com.example.tfg_hija.database.AppDatabase;
import java.util.ArrayList;
import java.util.List;

public class NewGuideFragment extends Fragment {

    private EditText editTextTitle, editTextIntroduction, editTextMainTag, editTextTags;
    private LinearLayout contentContainer;
    private Button btnAddStep, btnAddParagraph, btnPublish;
    private List<GuideContentItem> contentItems;
    private int stepCounter = 1;

    public NewGuideFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_new_guide, container, false);
        contentItems = new ArrayList<>();

        // Vinculación de vistas
        editTextTitle = view.findViewById(R.id.edit_text_title);
        editTextIntroduction = view.findViewById(R.id.edit_text_introduction);
        editTextMainTag = view.findViewById(R.id.edit_text_main_tag);
        editTextTags = view.findViewById(R.id.edit_text_tags);
        contentContainer = view.findViewById(R.id.content_container);

        btnAddStep = view.findViewById(R.id.btn_add_step);
        btnAddParagraph = view.findViewById(R.id.btn_add_paragraph);
        btnPublish = view.findViewById(R.id.btn_publish);

        btnAddStep.setOnClickListener(v -> addStep());
        btnAddParagraph.setOnClickListener(v -> addParagraph());
        btnPublish.setOnClickListener(v -> publishGuide());

        // Añadimos un paso inicial por defecto para facilitar
        addStep();

        return view;
    }

    private void addStep() {
        View stepView = LayoutInflater.from(getContext()).inflate(R.layout.item_guide_content, contentContainer, false);
        TextView itemLabel = stepView.findViewById(R.id.item_label);
        itemLabel.setText("Paso " + stepCounter);

        GuideContentItem item = new GuideContentItem();
        item.setType("STEP");
        item.setStepNumber(stepCounter);
        item.setView(stepView);
        contentItems.add(item);

        // Botón eliminar paso (opcional, lógica simple)
        View btnRemove = stepView.findViewById(R.id.btn_remove);
        if(btnRemove != null) {
            btnRemove.setOnClickListener(v -> {
                contentContainer.removeView(stepView);
                contentItems.remove(item);
            });
        }

        contentContainer.addView(stepView);
        stepCounter++;
    }

    private void addParagraph() {
        View paragraphView = LayoutInflater.from(getContext()).inflate(R.layout.item_guide_content, contentContainer, false);
        TextView itemLabel = paragraphView.findViewById(R.id.item_label);
        itemLabel.setText("Párrafo extra");

        GuideContentItem item = new GuideContentItem();
        item.setType("PARAGRAPH");
        item.setView(paragraphView);
        contentItems.add(item);

        // Botón eliminar
        View btnRemove = paragraphView.findViewById(R.id.btn_remove);
        if(btnRemove != null) {
            btnRemove.setOnClickListener(v -> {
                contentContainer.removeView(paragraphView);
                contentItems.remove(item);
            });
        }

        contentContainer.addView(paragraphView);
    }

    private void publishGuide() {
        String title = editTextTitle.getText().toString().trim();
        String intro = editTextIntroduction.getText().toString().trim();
        String mainTag = editTextMainTag.getText().toString().trim();

        if (title.isEmpty() || intro.isEmpty()) {
            Toast.makeText(getContext(), "Por favor, rellena el título y la introducción", Toast.LENGTH_SHORT).show();
            return;
        }

        // LEEMOS EL AUTOR REAL DE LA SESIÓN
        android.content.SharedPreferences prefs = getActivity().getSharedPreferences("UserSession", android.content.Context.MODE_PRIVATE);
        String currentAuthor = prefs.getString("username", "Usuario EduDAM");

        // CREAMOS LA GUÍA CON EL AUTOR DINÁMICO
        FeedItem newGuide = new FeedItem(
                FeedItem.TYPE_GUIDE,
                title,
                intro, // Usamos la intro como resumen de la tarjeta
                mainTag.isEmpty() ? "General" : mainTag,
                0,
                0,
                currentAuthor
        );

        // GUARDAMOS EN LA BASE DE DATOS
        AppDatabase.getInstance(getContext()).feedDao().insertItem(newGuide);

        // SALIDA SEGURA: VOLVEMOS SIN CRASHEOS
        Toast.makeText(getContext(), "¡Guía publicada!", Toast.LENGTH_SHORT).show();

        if (getActivity() instanceof MainActivity) {
            MainActivity mainActivity = (MainActivity) getActivity();
            mainActivity.loadFragment(new GuidesFragment());
            mainActivity.setToolbarTitle("Guías");
            mainActivity.getBottomNavigationView().setVisibility(android.view.View.VISIBLE);
            mainActivity.getBottomNavigationView().setSelectedItemId(R.id.nav_guides);
        }
    }
}