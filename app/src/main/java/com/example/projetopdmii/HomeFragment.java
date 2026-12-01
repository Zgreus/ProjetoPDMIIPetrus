package com.example.projetopdmii;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.cardQuiz).setOnClickListener(v -> navegar(R.id.nav_quiz));
        view.findViewById(R.id.cardMusica).setOnClickListener(v -> navegar(R.id.nav_musica));
        view.findViewById(R.id.cardConteudo).setOnClickListener(v -> navegar(R.id.nav_conteudo));
    }

    private void navegar(int itemId) {
        ((DrawerActivity) requireActivity()).navegarPara(itemId);
    }
}
