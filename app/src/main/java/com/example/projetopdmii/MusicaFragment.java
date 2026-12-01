package com.example.projetopdmii;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class MusicaFragment extends Fragment {

    private MediaPlayer mediaPlayer;
    private SeekBar seekBar;
    private Handler handler;

    private TextView textoMusica;
    private TextView tempoAtual;
    private TextView tempoRestante;

    private ImageView anterior;
    private ImageView proxima;
    private ImageView playPause;
    private ImageView stop;

    private Button btnConteudo;

    private int musicaAtual = 0;

    private final int[] musicas = {
            R.raw.musica1,
            R.raw.musica2,
            R.raw.musica3,
            R.raw.musica4,
            R.raw.musica5
    };

    private final String[] nomes = {
            "Música 1",
            "Música 2",
            "Música 3",
            "Música 4",
            "Música 5"
    };

    public MusicaFragment() {
        super(R.layout.fragment_musica);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        seekBar = view.findViewById(R.id.seekBar);

        textoMusica = view.findViewById(R.id.textView);
        tempoAtual = view.findViewById(R.id.textView3);
        tempoRestante = view.findViewById(R.id.textView4);

        anterior = view.findViewById(R.id.imageView);
        proxima = view.findViewById(R.id.imageView2);

        playPause = view.findViewById(R.id.imgPlayPause);
        stop = view.findViewById(R.id.imgStop);

        btnConteudo = view.findViewById(R.id.btnTela03);

        handler = new Handler(Looper.getMainLooper());

        view.findViewById(R.id.card1).setOnClickListener(v -> selecionarMusica(0));
        view.findViewById(R.id.card2).setOnClickListener(v -> selecionarMusica(1));
        view.findViewById(R.id.card3).setOnClickListener(v -> selecionarMusica(2));
        view.findViewById(R.id.card4).setOnClickListener(v -> selecionarMusica(3));
        view.findViewById(R.id.card5).setOnClickListener(v -> selecionarMusica(4));

        anterior.setOnClickListener(v -> {

            musicaAtual--;

            if (musicaAtual < 0) {
                musicaAtual = musicas.length - 1;
            }

            selecionarMusica(musicaAtual);
        });

        proxima.setOnClickListener(v -> {

            musicaAtual++;

            if (musicaAtual >= musicas.length) {
                musicaAtual = 0;
            }

            selecionarMusica(musicaAtual);
        });

        playPause.setOnClickListener(v -> {

            if (mediaPlayer == null) {

                selecionarMusica(musicaAtual);

            } else if (mediaPlayer.isPlaying()) {

                mediaPlayer.pause();

                playPause.setImageResource(R.drawable.play_circle_48px);

            } else {

                mediaPlayer.start();

                playPause.setImageResource(R.drawable.pause_circle_48px);

                atualizarSeekBar();
            }
        });

        stop.setOnClickListener(v -> {

            if (mediaPlayer != null) {

                mediaPlayer.pause();
                mediaPlayer.seekTo(0);

                seekBar.setProgress(0);

                tempoAtual.setText("00:00");

                playPause.setImageResource(R.drawable.play_circle_48px);
            }
        });

        btnConteudo.setOnClickListener(v ->
                ((DrawerActivity) requireActivity()).navegarPara(R.id.nav_conteudo));

        seekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

                        if (fromUser && mediaPlayer != null) {

                            try {
                                mediaPlayer.seekTo(progress);
                            } catch (Exception ignored) {
                            }
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );
    }

    private void selecionarMusica(int posicao) {

        pararMusica();

        musicaAtual = posicao;

        try {

            mediaPlayer = MediaPlayer.create(requireContext(), musicas[musicaAtual]);

        } catch (Exception e) {

            mediaPlayer = null;
        }

        if (mediaPlayer == null) {

            playPause.setImageResource(R.drawable.play_circle_48px);

            Toast.makeText(
                    requireContext(),
                    "Não foi possível reproduzir a Música " + (musicaAtual + 1),
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        textoMusica.setText(nomes[musicaAtual]);

        seekBar.setMax(mediaPlayer.getDuration());

        seekBar.setProgress(0);

        tempoAtual.setText("00:00");

        tempoRestante.setText(formatarTempo(mediaPlayer.getDuration()));

        mediaPlayer.setOnErrorListener((mp, what, extra) -> {

            if (handler != null) {
                handler.removeCallbacksAndMessages(null);
            }

            playPause.setImageResource(R.drawable.play_circle_48px);

            Toast.makeText(
                    requireContext(),
                    "Erro ao reproduzir esta música.",
                    Toast.LENGTH_SHORT
            ).show();

            try {
                mp.reset();
                mp.release();
            } catch (Exception ignored) {
            }

            mediaPlayer = null;

            return true;
        });

        mediaPlayer.setOnCompletionListener(mp -> {

            seekBar.setProgress(0);

            tempoAtual.setText("00:00");

            tempoRestante.setText(formatarTempo(mp.getDuration()));

            playPause.setImageResource(R.drawable.play_circle_48px);
        });

        try {

            mediaPlayer.start();

            playPause.setImageResource(R.drawable.pause_circle_48px);

            atualizarSeekBar();

        } catch (Exception e) {

            playPause.setImageResource(R.drawable.play_circle_48px);

            Toast.makeText(
                    requireContext(),
                    "Não foi possível iniciar esta música.",
                    Toast.LENGTH_SHORT
            ).show();
        }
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

        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
    }

    private void atualizarSeekBar() {

        if (mediaPlayer != null && mediaPlayer.isPlaying()) {

            int atual = mediaPlayer.getCurrentPosition();

            int total = mediaPlayer.getDuration();

            seekBar.setProgress(atual);

            tempoAtual.setText(formatarTempo(atual));

            tempoRestante.setText(formatarTempo(total - atual));

            handler.postDelayed(this::atualizarSeekBar, 500);
        }
    }

    private String formatarTempo(int tempo) {

        int segundos = tempo / 1000;

        int minutos = segundos / 60;

        segundos = segundos % 60;

        return String.format("%02d:%02d", minutos, segundos);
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
