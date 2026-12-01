package com.example.projetopdmii;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;

public class ConteudoFragment extends Fragment {

    private ViewPager2 viewPager;
    private ArrayList<Slide> lista;

    private Button btnVoltar;
    private ImageView imgSom;
    private TextView textoFilosofia;

    private MediaPlayer mediaPlayer;

    public ConteudoFragment() {
        super(R.layout.fragment_conteudo);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewPager = view.findViewById(R.id.viewpager);
        btnVoltar = view.findViewById(R.id.btnVoltar);
        imgSom = view.findViewById(R.id.imgSom);
        textoFilosofia = view.findViewById(R.id.textoFilosofia);

        lista = new ArrayList<>();

        lista.add(new Slide(
                "O Devaneio",
                R.drawable.img1,
                "Existe um momento em que o mundo exterior deixa de ser suficiente. A mente se afasta do presente e começa a construir seus próprios caminhos. O devaneio pode ser uma fuga, mas também pode ser uma forma de observar aquilo que normalmente passa despercebido.\n\nEntre pensamentos, lembranças e possibilidades que nunca aconteceram, o indivíduo encontra um espaço que pertence somente a ele. É nesse espaço que perguntas aparecem sem serem convidadas: quem somos, para onde estamos indo e por que continuamos caminhando quando nem sempre sabemos o destino."
        ));

        lista.add(new Slide(
                "A Solidão",
                R.drawable.img2,
                "A solidão não é necessariamente a ausência de pessoas. É possível estar cercado por multidões e ainda sentir uma distância impossível de atravessar.\n\nExiste uma solidão que nasce quando percebemos que nenhuma outra pessoa pode experimentar exatamente aquilo que existe dentro de nós. Pensamentos, medos, lembranças e sentimentos permanecem presos à nossa própria consciência.\n\nTalvez seja por isso que a solidão possa ser tão silenciosa. Ela não precisa de paredes. Basta perceber que, por mais próximos que estejamos de alguém, existe sempre uma parte de nós que permanece inacessível."
        ));

        lista.add(new Slide(
                "A Melancolia",
                R.drawable.img3,
                "A melancolia parece habitar os intervalos. Ela aparece quando lembranças antigas encontram aquilo que somos no presente. Não é simplesmente tristeza, mas uma consciência profunda da passagem do tempo e daquilo que não pode ser recuperado.\n\nHá coisas que terminam sem realmente desaparecer. Pessoas mudam, lugares deixam de existir da mesma maneira e versões antigas de nós mesmos ficam para trás. A melancolia nasce, muitas vezes, da percepção de que viver também significa perder continuamente aquilo que já foi vivido.\n\nAinda assim, reconhecer essa impermanência pode tornar cada momento mais consciente."
        ));

        lista.add(new Slide(
                "O Absurdo",
                R.drawable.img4,
                "O absurdo surge quando a necessidade humana por respostas encontra o silêncio do mundo. Procuramos significado, ordem e propósito, mas o universo não oferece necessariamente nenhuma dessas coisas.\n\nPara Albert Camus, essa contradição não deveria ser escondida por respostas fáceis. O absurdo precisa ser encarado. Não existe garantia de que nossas perguntas terão uma resposta definitiva, nem de que a existência possui um propósito previamente estabelecido.\n\nDiante disso, surge uma escolha: abandonar a busca ou continuar vivendo mesmo sem uma resposta final. Camus encontra na revolta uma maneira de permanecer diante do absurdo sem fingir que ele não existe."
        ));

        lista.add(new Slide(
                "Caos e Existência",
                R.drawable.img5,
                "O caos faz parte da existência. Tentamos organizar acontecimentos, encontrar padrões e transformar a realidade em algo compreensível. Porém, nem tudo se encaixa. Algumas coisas simplesmente acontecem.\n\nA consciência dessa desordem pode produzir angústia. Quando percebemos que não controlamos completamente o futuro, as certezas começam a desaparecer. É nesse espaço que podem surgir sentimentos como vazio, ansiedade, melancolia e desesperança.\n\nMas talvez existir seja justamente aprender a caminhar sem possuir todas as respostas. O mundo não precisa ser perfeitamente ordenado para que uma vida tenha valor. Mesmo diante do caos, ainda podemos escolher nossos caminhos, construir vínculos, criar significados e continuar."
        ));

        SlideAdapter adapter = new SlideAdapter(lista);

        viewPager.setAdapter(adapter);

        textoFilosofia.setText(lista.get(0).getTexto());

        viewPager.registerOnPageChangeCallback(
                new ViewPager2.OnPageChangeCallback() {

                    @Override
                    public void onPageSelected(int position) {

                        super.onPageSelected(position);

                        textoFilosofia.setText(lista.get(position).getTexto());
                    }
                }
        );

        btnVoltar.setOnClickListener(v ->
                ((DrawerActivity) requireActivity()).navegarPara(R.id.nav_musica));

        imgSom.setOnClickListener(v -> {

            if (mediaPlayer == null) {

                try {

                    mediaPlayer = MediaPlayer.create(requireContext(), R.raw.musica_ambient_mp3);

                } catch (Exception e) {

                    mediaPlayer = null;
                }

                if (mediaPlayer == null) {

                    Toast.makeText(
                            requireContext(),
                            "Não foi possível reproduzir a música.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                mediaPlayer.setOnErrorListener((mp, what, extra) -> {

                    imgSom.setImageResource(R.drawable.play_circle_48px);

                    try {
                        mp.reset();
                        mp.release();
                    } catch (Exception ignored) {
                    }

                    mediaPlayer = null;

                    return true;
                });

                mediaPlayer.setOnCompletionListener(mp -> {

                    imgSom.setImageResource(R.drawable.play_circle_48px);

                    pararMusica();
                });

                mediaPlayer.start();

                imgSom.setImageResource(R.drawable.pause_circle_48px);

            } else if (mediaPlayer.isPlaying()) {

                mediaPlayer.pause();

                imgSom.setImageResource(R.drawable.play_circle_48px);

            } else {

                mediaPlayer.start();

                imgSom.setImageResource(R.drawable.pause_circle_48px);
            }
        });
    }

    private void pararMusica() {

        if (mediaPlayer != null) {

            try {

                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }

            } catch (Exception ignored) {
            }

            try {
                mediaPlayer.release();
            } catch (Exception ignored) {
            }

            mediaPlayer = null;
        }

        if (imgSom != null) {

            imgSom.setImageResource(R.drawable.play_circle_48px);
        }
    }

    @Override
    public void onPause() {

        super.onPause();

        pararMusica();
    }

    @Override
    public void onDestroyView() {

        pararMusica();

        super.onDestroyView();
    }
}
