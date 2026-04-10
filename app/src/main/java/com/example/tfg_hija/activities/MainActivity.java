package com.example.tfg_hija.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.example.tfg_hija.models.FeedItem;
import com.example.tfg_hija.utils.AvatarUtils; // 💡 NUESTRA CLASE SALVAVIDAS
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import com.example.tfg_hija.R;
import com.example.tfg_hija.fragments.*;

/**
 * MAIN ACTIVITY (Actividad Principal)
 * Actúa como un "contenedor hueco". Su única misión es gestionar el menú inferior,
 * el menú lateral y decidir qué Fragment (pantalla) se inyecta en el hueco central.
 */
public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private Toolbar toolbar;
    private TextView toolbarTitle;
    private ImageView profileImageToolbar;
    private PopupMenu createPopupMenu;

    private SharedPreferences sharedPreferences;
    public static final String PREFS_NAME = "UserSession";
    private static final String KEY_LOGGED_IN = "isLoggedIn";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // IMPORTANTE: Seguridad de si no hay sesión, le echamos a la pantalla de Login
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (!sharedPreferences.getBoolean(KEY_LOGGED_IN, false)) {
            goToLoginActivity();
            return;
        }

        setContentView(R.layout.activity_main);

        // Vinculación de vistas
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        toolbar = findViewById(R.id.toolbar);
        toolbarTitle = findViewById(R.id.toolbar_title);
        profileImageToolbar = findViewById(R.id.profile_image_toolbar);

        // --- ACTUALIZAR DATOS DINÁMICOS DEL MENÚ LATERAL ---
        View headerView = navigationView.getHeaderView(0);
        if (headerView == null) {
            headerView = navigationView.inflateHeaderView(R.layout.nav_header);
        }

        TextView navUsername = headerView.findViewById(R.id.username_header);
        TextView navEmail = headerView.findViewById(R.id.email_header);
        ImageView navProfileImage = headerView.findViewById(R.id.profile_image_header);

        String currentName = sharedPreferences.getString("username", "Usuario EduDAM");
        String currentEmail = sharedPreferences.getString("email", "usuario@edudam.com");

        if (navUsername != null) navUsername.setText(currentName);
        if (navEmail != null) navEmail.setText(currentEmail);

        // Usamos nuestra utilidad de avatares
        int avatarRes = AvatarUtils.getAvatarResource(currentName);

        if (navProfileImage != null) navProfileImage.setImageResource(avatarRes);
        if (profileImageToolbar != null) profileImageToolbar.setImageResource(avatarRes);
        // -----------------------------------------------------------

        setSupportActionBar(toolbar);
        profileImageToolbar.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.END));

        setupNavigationDrawer();
        setupCreatePopupMenu();

        /**
         * El metodo tradicional onBackPressed() está obsoleto, por lo que usamos el Dispatcher,
         * que permite interceptar el botón atrás físico del móvil de forma más segura.
         * Tiene una lógica de "cascada":
         * 1º ¿Menú abierto? Lo cierra.
         * 2º ¿Hay historial de Fragments? Vuelve al anterior.
         * 3º ¿No estás en Inicio? Te lleva a Inicio.
         * 4º ¿Estás en Inicio? Cierra la app.
         */
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                    drawerLayout.closeDrawer(GravityCompat.END);
                } else if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                } else if (bottomNavigationView.getSelectedItemId() != R.id.nav_home) {
                    loadFragment(new HomeFeedFragment());
                    bottomNavigationView.setSelectedItemId(R.id.nav_home);
                    toolbarTitle.setText("Inicio");
                } else {
                    finish();
                }
            }
        });

        // Cargar Inicio por defecto si es la primera vez que se abre la Activity
        if (savedInstanceState == null) {
            loadFragment(new HomeFeedFragment());
            toolbarTitle.setText("Inicio");
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
        }
    }

    private void setupCreatePopupMenu() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_create) {
                showCreatePopupMenu(bottomNavigationView);
                return false;
            }

            Fragment selectedFragment = null;
            String title = "";

            if (item.getItemId() == R.id.nav_home) {
                selectedFragment = new HomeFeedFragment();
                title = "Inicio";
            } else if (item.getItemId() == R.id.nav_guides) {
                selectedFragment = new GuidesFragment();
                title = "Guías";
            } else if (item.getItemId() == R.id.nav_discussions) {
                selectedFragment = new DiscussionsFragment();
                title = "Discusiones";
            } else if (item.getItemId() == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
                title = "Mi Perfil";
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                toolbarTitle.setText(title);
                bottomNavigationView.setVisibility(View.VISIBLE);
            }

            return true;
        });
    }

    private void showCreatePopupMenu(View anchorView) {
        createPopupMenu = new PopupMenu(this, anchorView);
        createPopupMenu.getMenuInflater().inflate(R.menu.popup_create_menu, createPopupMenu.getMenu());
        createPopupMenu.setGravity(Gravity.CENTER);

        createPopupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_new_guide) {
                loadFragment(new NewGuideFragment());
                toolbarTitle.setText("Nueva Guía");
                return true;
            } else if (item.getItemId() == R.id.menu_new_discussion) {
                loadFragment(new NewDiscussionFragment());
                toolbarTitle.setText("Nueva Discusión");
                return true;
            }
            return false;
        });
        createPopupMenu.show();
    }

    private void setupNavigationDrawer() {
        navigationView.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_my_profile) {
                loadFragment(new ProfileFragment());
                toolbarTitle.setText("Mi Perfil");
                bottomNavigationView.setSelectedItemId(R.id.nav_profile);
                item.setChecked(true);
            } else if (itemId == R.id.nav_friends) {
                loadFragment(new FriendsFragment());
                toolbarTitle.setText("Amigos");
                item.setChecked(true);
            } else if (itemId == R.id.nav_my_misions) {
                Toast.makeText(this, "Mis Misiones (próximamente)", Toast.LENGTH_SHORT).show();
            } else if (itemId == R.id.nav_saved_guides) {
                loadFragment(SavedContentFragment.newInstance(FeedItem.TYPE_GUIDE));
                toolbarTitle.setText("Guías Guardadas");
                item.setChecked(true);
            } else if (itemId == R.id.nav_saved_discussions) {
                loadFragment(SavedContentFragment.newInstance(FeedItem.TYPE_DISCUSSION));
                toolbarTitle.setText("Discusiones Guardadas");
                item.setChecked(true);
            } else if (itemId == R.id.nav_settings) {
                Toast.makeText(this, "Opciones (próximamente)", Toast.LENGTH_SHORT).show();
            } else if (itemId == R.id.nav_logout) {
                showLogoutDialog();
            }

            drawerLayout.closeDrawer(GravityCompat.END);
            return true;
        });

        navigationView.setCheckedItem(R.id.nav_my_profile);
    }

    /**
     * GESTOR DE TRANSICIONES
     * Cambia un Fragment por otro y lo añade al historial (BackStack) para poder volver.
     */
    public void loadFragment(Fragment fragment) {
        androidx.fragment.app.FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.nav_host_fragment, fragment);

        if (!(fragment instanceof HomeFeedFragment)) {
            transaction.addToBackStack(null);
        }

        transaction.commit();
        updateDrawerSelection(fragment);
    }

    private void updateDrawerSelection(Fragment fragment) {
        uncheckAllDrawerItems();
        if (fragment instanceof ProfileFragment) {
            setDrawerItemChecked(R.id.nav_my_profile);
        } else if (fragment instanceof FriendsFragment) {
            setDrawerItemChecked(R.id.nav_friends);
        } else if (fragment instanceof SavedContentFragment) {
            if (((SavedContentFragment) fragment).getContentType() == FeedItem.TYPE_GUIDE) {
                setDrawerItemChecked(R.id.nav_saved_guides);
            } else {
                setDrawerItemChecked(R.id.nav_saved_discussions);
            }
        }
    }

    private void uncheckAllDrawerItems() {
        Menu menu = navigationView.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            menu.getItem(i).setChecked(false);
        }
    }

    private void setDrawerItemChecked(int itemId) {
        MenuItem item = navigationView.getMenu().findItem(itemId);
        if (item != null) item.setChecked(true);
    }

    private void logout() {
        sharedPreferences.edit().putBoolean(KEY_LOGGED_IN, false).apply();
        goToLoginActivity();
    }

    private void goToLoginActivity() {
        startActivity(new Intent(MainActivity.this, LoginActivity.class));
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que quieres cerrar sesión?")
                .setPositiveButton("Sí", (dialog, which) -> logout())
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        getOnBackPressedDispatcher().onBackPressed();
        return true;
    }

    public BottomNavigationView getBottomNavigationView() {
        return bottomNavigationView;
    }

    public void goToLogin() {
        goToLoginActivity();
    }

    /**
     * METODO AUXILIAR PARA LOS FRAGMENTS
     * Permite que cualquier Fragment cambie el título de la barra superior (Toolbar)
     * al navegar, manteniendo la experiencia de usuario fluida.
     */
    public void setToolbarTitle(String title) {
        if (toolbarTitle != null) {
            toolbarTitle.setText(title);
        }
    }
}