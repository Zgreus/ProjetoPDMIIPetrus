package com.example.projetopdmii;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;

public class QuizFragment extends Fragment {

    private static final String[] LETRAS = {"A", "B", "C", "D"};

    private final ArrayList<Pergunta> perguntas = new ArrayList<>();

    private int indice = 0;
    private int acertos = 0;
    private int erros = 0;
    private boolean verificada = false;
    private boolean acertouAtual = false;
    private boolean finalizado = false;

    private TextView tvAcertos;
    private TextView tvErros;
    private TextView tvPergunta;
    private TextView tvPercentual;
    private TextView tvEnunciado;
    private LinearProgressIndicator progresso;
    private RadioGroup radioGroup;
    private RadioButton[] opcoes;
    private Button btnVerificar;
    private Button btnProximo;

    public QuizFragment() {
        super(R.layout.fragment_quiz);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        criarListaDePerguntas();

        if (savedInstanceState != null) {
            indice = savedInstanceState.getInt("indice");
            acertos = savedInstanceState.getInt("acertos");
            erros = savedInstanceState.getInt("erros");
            verificada = savedInstanceState.getBoolean("verificada");
            acertouAtual = savedInstanceState.getBoolean("acertouAtual");
            finalizado = savedInstanceState.getBoolean("finalizado");
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvAcertos = view.findViewById(R.id.tvAcertos);
        tvErros = view.findViewById(R.id.tvErros);
        tvPergunta = view.findViewById(R.id.tvPergunta);
        tvPercentual = view.findViewById(R.id.tvPercentual);
        tvEnunciado = view.findViewById(R.id.tvEnunciado);
        progresso = view.findViewById(R.id.progressoQuiz);
        radioGroup = view.findViewById(R.id.radioGroup);
        btnVerificar = view.findViewById(R.id.btnVerificar);
        btnProximo = view.findViewById(R.id.btnProximo);

        opcoes = new RadioButton[]{
                view.findViewById(R.id.opcaoA),
                view.findViewById(R.id.opcaoB),
                view.findViewById(R.id.opcaoC),
                view.findViewById(R.id.opcaoD)
        };

        btnVerificar.setOnClickListener(v -> verificarResposta());
        btnProximo.setOnClickListener(v -> proximaPergunta());

        atualizarPlacar();
        mostrarPergunta();
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);

        if (verificada) {
            pintarResultado();
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putInt("indice", indice);
        outState.putInt("acertos", acertos);
        outState.putInt("erros", erros);
        outState.putBoolean("verificada", verificada);
        outState.putBoolean("acertouAtual", acertouAtual);
        outState.putBoolean("finalizado", finalizado);
    }

    private void mostrarPergunta() {
        Pergunta p = perguntas.get(indice);

        tvEnunciado.setText(p.getPergunta());
        opcoes[0].setText(p.getOpcaoA());
        opcoes[1].setText(p.getOpcaoB());
        opcoes[2].setText(p.getOpcaoC());
        opcoes[3].setText(p.getOpcaoD());

        radioGroup.clearCheck();
        for (RadioButton rb : opcoes) {
            rb.setEnabled(true);
            rb.setBackgroundResource(R.drawable.bg_option);
        }

        int total = perguntas.size();
        int percentual = (indice + 1) * 100 / total;

        tvPergunta.setText(getString(R.string.quiz_pergunta_x_de_y, indice + 1, total));
        tvPercentual.setText(getString(R.string.quiz_percentual, percentual));
        progresso.setProgressCompat(percentual, true);

        atualizarBotoes();
    }

    private void atualizarBotoes() {
        btnVerificar.setEnabled(!verificada);
        btnProximo.setEnabled(verificada);

        if (finalizado) {
            btnProximo.setText(R.string.quiz_reiniciar);
        } else if (indice == perguntas.size() - 1) {
            btnProximo.setText(R.string.quiz_finalizar);
        } else {
            btnProximo.setText(R.string.quiz_proximo);
        }
    }

    private void atualizarPlacar() {
        tvAcertos.setText(getString(R.string.quiz_acertos, acertos));
        tvErros.setText(getString(R.string.quiz_erros, erros));
    }

    private void verificarResposta() {
        int marcado = radioGroup.getCheckedRadioButtonId();

        if (marcado == -1) {
            Toast.makeText(requireContext(), R.string.quiz_selecione, Toast.LENGTH_SHORT).show();
            return;
        }

        String escolhida = "";
        for (int i = 0; i < opcoes.length; i++) {
            if (opcoes[i].getId() == marcado) {
                escolhida = LETRAS[i];
            }
        }

        acertouAtual = escolhida.equalsIgnoreCase(perguntas.get(indice).getGabarito());
        verificada = true;

        pintarResultado();
        atualizarBotoes();
    }

    private void pintarResultado() {
        String gabarito = perguntas.get(indice).getGabarito();
        int marcado = radioGroup.getCheckedRadioButtonId();

        for (int i = 0; i < opcoes.length; i++) {
            RadioButton rb = opcoes[i];
            rb.setEnabled(false);

            if (LETRAS[i].equalsIgnoreCase(gabarito)) {
                rb.setBackgroundResource(R.drawable.bg_option_correct);
            } else if (rb.getId() == marcado) {
                rb.setBackgroundResource(R.drawable.bg_option_wrong);
            }
        }
    }

    private void proximaPergunta() {
        if (finalizado) {
            reiniciar();
            return;
        }

        if (acertouAtual) {
            acertos++;
        } else {
            erros++;
        }
        acertouAtual = false;
        atualizarPlacar();

        if (indice < perguntas.size() - 1) {
            indice++;
            verificada = false;
            mostrarPergunta();
        } else {
            finalizado = true;
            atualizarBotoes();
            mostrarResultadoFinal();
        }
    }

    private void mostrarResultadoFinal() {
        int total = perguntas.size();
        int percentual = acertos * 100 / total;

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.quiz_fim_titulo)
                .setMessage(getString(R.string.quiz_fim_mensagem, acertos, total, percentual))
                .setPositiveButton(R.string.quiz_reiniciar, (dialog, which) -> reiniciar())
                .setNegativeButton(R.string.fechar, null)
                .show();
    }

    private void reiniciar() {
        indice = 0;
        acertos = 0;
        erros = 0;
        verificada = false;
        acertouAtual = false;
        finalizado = false;

        atualizarPlacar();
        mostrarPergunta();
    }

    private void criarListaDePerguntas() {
        perguntas.clear();

        perguntas.add(new Pergunta(
                "Segundo o texto \"O Devaneio\", além de poder ser uma fuga, o devaneio também pode ser:",
                "Uma forma de esquecer o passado", "Uma forma de observar aquilo que normalmente passa despercebido", "Uma forma de controlar o futuro", "Uma forma de evitar qualquer pensamento", "B"));

        perguntas.add(new Pergunta(
                "Onde o indivíduo encontra, no devaneio, um espaço que pertence somente a ele?",
                "No mundo exterior", "Na companhia de outras pessoas", "Entre pensamentos, lembranças e possibilidades que nunca aconteceram", "Nas respostas definitivas da filosofia", "C"));

        perguntas.add(new Pergunta(
                "Que perguntas, segundo o texto, aparecem sem serem convidadas durante o devaneio?",
                "Quem somos, para onde estamos indo e por que continuamos caminhando", "Quanto tempo falta e quem vai nos ajudar", "O que o mundo espera de nós e como agradá-lo", "Onde moramos e o que vamos comer", "A"));

        perguntas.add(new Pergunta(
                "Segundo o texto \"A Solidão\", a solidão:",
                "Só existe quando estamos fisicamente sozinhos", "É sempre causada por brigas com outras pessoas", "É um sinal de fraqueza", "Pode existir mesmo quando estamos cercados por multidões", "D"));

        perguntas.add(new Pergunta(
                "De acordo com o texto, existe uma solidão que nasce quando percebemos que:",
                "Nenhuma outra pessoa pode experimentar exatamente aquilo que existe dentro de nós", "Ninguém nos escreve mais", "Perdemos todas as nossas lembranças", "O mundo exterior é suficiente para nós", "A"));

        perguntas.add(new Pergunta(
                "Por que o texto afirma que a solidão pode ser tão silenciosa?",
                "Porque só acontece à noite", "Porque ela não precisa de paredes", "Porque só ocorre em lugares vazios", "Porque as pessoas nunca falam sobre ela", "B"));

        perguntas.add(new Pergunta(
                "Segundo o texto \"A Melancolia\", quando ela aparece?",
                "Quando estamos cercados por multidões", "Quando temos todas as respostas", "Quando lembranças antigas encontram aquilo que somos no presente", "Quando o universo oferece um propósito", "C"));

        perguntas.add(new Pergunta(
                "Segundo o texto, a melancolia não é simplesmente tristeza, mas uma consciência profunda:",
                "Da injustiça do mundo", "Do silêncio dos outros", "Do excesso de ordem na vida", "Da passagem do tempo e daquilo que não pode ser recuperado", "D"));

        perguntas.add(new Pergunta(
                "Segundo o texto, a melancolia nasce muitas vezes da percepção de que viver também significa:",
                "Perder continuamente aquilo que já foi vivido", "Esquecer completamente o passado", "Evitar qualquer mudança", "Acumular certezas", "A"));

        perguntas.add(new Pergunta(
                "Segundo o texto, o que reconhecer a impermanência pode proporcionar?",
                "Mais angústia e desesperança", "Tornar cada momento mais consciente", "Impedir que as pessoas mudem", "Fazer o tempo parar", "B"));

        perguntas.add(new Pergunta(
                "Segundo o texto \"O Absurdo\", o absurdo surge quando:",
                "O mundo nos dá todas as respostas", "Deixamos de fazer perguntas", "A necessidade humana por respostas encontra o silêncio do mundo", "Conseguimos organizar todos os acontecimentos", "C"));

        perguntas.add(new Pergunta(
                "Qual filósofo é citado no texto sobre o absurdo?",
                "Platão", "Nietzsche", "Sartre", "Albert Camus", "D"));

        perguntas.add(new Pergunta(
                "Para Camus, como a contradição do absurdo deve ser tratada?",
                "Deve ser encarada, sem ser escondida por respostas fáceis", "Deve ser ignorada", "Deve ser resolvida com uma resposta definitiva", "Deve ser evitada a qualquer custo", "A"));

        perguntas.add(new Pergunta(
                "Que atitude Camus encontra para permanecer diante do absurdo sem fingir que ele não existe?",
                "A fuga", "A revolta", "A resignação", "O isolamento", "B"));

        perguntas.add(new Pergunta(
                "A frase \"É preciso imaginar Sísifo feliz\", exibida na tela Home, pertence a qual obra?",
                "A Peste", "O Estrangeiro", "O Mito de Sísifo", "A Queda", "C"));

        perguntas.add(new Pergunta(
                "Segundo o texto \"Caos e Existência\", a consciência da desordem pode produzir:",
                "Certeza absoluta", "Controle total do futuro", "Tranquilidade permanente", "Angústia", "D"));

        perguntas.add(new Pergunta(
                "Quando percebemos que não controlamos completamente o futuro, o que começa a desaparecer, segundo o texto?",
                "As certezas", "As lembranças", "Os vínculos", "O tempo", "A"));

        perguntas.add(new Pergunta(
                "Segundo o texto, talvez existir seja justamente:",
                "Encontrar todas as respostas", "Aprender a caminhar sem possuir todas as respostas", "Eliminar o caos do mundo", "Evitar qualquer incerteza", "B"));

        perguntas.add(new Pergunta(
                "Mesmo diante do caos, o que o texto diz que ainda podemos fazer?",
                "Desistir de buscar significado", "Esperar que tudo se organize sozinho", "Escolher nossos caminhos, construir vínculos, criar significados e continuar", "Controlar completamente o futuro", "C"));

        perguntas.add(new Pergunta(
                "Diante do absurdo, que escolha surge segundo o texto?",
                "Aceitar respostas fáceis", "Ignorar a existência do absurdo", "Esperar que o universo ofereça um propósito", "Abandonar a busca ou continuar vivendo mesmo sem uma resposta final", "D"));
    }
}
