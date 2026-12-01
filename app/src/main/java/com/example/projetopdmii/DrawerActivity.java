package com.example.projetopdmii;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

public class DrawerActivity extends AppCompatActivity {

    private static final String KEY_ITEM_ATUAL = "item_atual";

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private int itemAtual = R.id.nav_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_drawer);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        View appBar = findViewById(R.id.appBar);
        View container = findViewById(R.id.containerFragments);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.conteudoPrincipal), (v, insets) -> {
            Insets sb = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            appBar.setPadding(sb.left, sb.top, sb.right, 0);
            container.setPadding(sb.left, 0, sb.right, sb.bottom);
            return insets;
        });

        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.abrir_menu, R.string.fechar_menu);
        toggle.getDrawerArrowDrawable().setColor(Color.WHITE);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            navegarPara(id);
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        if (savedInstanceState == null) {
            mostrarFragment(R.id.nav_home);
        } else {
            itemAtual = savedInstanceState.getInt(KEY_ITEM_ATUAL, R.id.nav_home);
            atualizarTitulo(itemAtual);
            navigationView.setCheckedItem(itemAtual);
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (itemAtual != R.id.nav_home) {
                    mostrarFragment(R.id.nav_home);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    public void navegarPara(int itemId) {
        if (itemId == itemAtual && getSupportFragmentManager().findFragmentById(R.id.containerFragments) != null) {
            return;
        }
        mostrarFragment(itemId);
    }

    private void mostrarFragment(int itemId) {
        Fragment fragment;

        if (itemId == R.id.nav_quiz) {
            fragment = new QuizFragment();
        } else if (itemId == R.id.nav_musica) {
            fragment = new MusicaFragment();
        } else if (itemId == R.id.nav_conteudo) {
            fragment = new ConteudoFragment();
        } else if (itemId == R.id.nav_sobre) {
            fragment = new SobreFragment();
        } else {
            itemId = R.id.nav_home;
            fragment = new HomeFragment();
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.containerFragments, fragment)
                .commit();

        itemAtual = itemId;
        atualizarTitulo(itemId);
        navigationView.setCheckedItem(itemId);
    }

    private void atualizarTitulo(int itemId) {
        int titulo;

        if (itemId == R.id.nav_quiz) {
            titulo = R.string.menu_quiz;
        } else if (itemId == R.id.nav_musica) {
            titulo = R.string.menu_musica;
        } else if (itemId == R.id.nav_conteudo) {
            titulo = R.string.menu_conteudo;
        } else if (itemId == R.id.nav_sobre) {
            titulo = R.string.menu_sobre;
        } else {
            titulo = R.string.menu_home;
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(titulo);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_ITEM_ATUAL, itemAtual);
    }
}
