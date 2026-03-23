import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class Guloso {
    public static class Resultado {
        private final List<Solucao> topSolucoes;
        private final int iteracoes;
        private final int solucoesValidas;
        private final long tempoTotalMs;

        public Resultado(List<Solucao> topSolucoes, int iteracoes, int solucoesValidas, long tempoTotalMs) {
            this.topSolucoes = topSolucoes;
            this.iteracoes = iteracoes;
            this.solucoesValidas = solucoesValidas;
            this.tempoTotalMs = tempoTotalMs;
        }

        public List<Solucao> getTopSolucoes() {
            return topSolucoes;
        }

        public int getIteracoes() {
            return iteracoes;
        }

        public int getSolucoesValidas() {
            return solucoesValidas;
        }

        public long getTempoTotalMs() {
            return tempoTotalMs;
        }
    }

    private final ConstrucaoGulosa construcao;
    private final Avaliador avaliador;

    public Guloso(Random random, Avaliador.Pesos pesosAvaliacao) {
        this.construcao = new ConstrucaoGulosa(random);
        this.avaliador = new Avaliador(pesosAvaliacao);
    }

    public Resultado executar(InstanciaProblema instancia, int iteracoes) {
        long inicio = System.nanoTime();
        List<Solucao> melhores = new ArrayList<>();
        int validas = 0;

        for (int iteracao = 1; iteracao <= iteracoes; iteracao++) {
            Grade construida = construcao.construir(instancia);
            if (construida == null) {
                System.out.printf("Iteracao %d -> sem solucao viavel na construcao gulosa%n", iteracao);
                continue;
            }

            Avaliador.DetalhesPontuacao detalhes = avaliador.avaliarDetalhado(construida, instancia);
            if (!detalhes.isValida()) {
                System.out.printf("Iteracao %d -> solucao invalida na construcao gulosa%n", iteracao);
                continue;
            }

            int score = detalhes.getPontuacaoTotal();
            validas++;
            System.out.printf("Iteracao %d -> %d pontos (guloso)%n", iteracao, score);
            adicionarTop5(melhores, new Solucao(construida.cloneDeep(), score, iteracao, detalhes));
        }

        long tempoMs = (System.nanoTime() - inicio) / 1_000_000;
        return new Resultado(melhores, iteracoes, validas, tempoMs);
    }

    private void adicionarTop5(List<Solucao> melhores, Solucao candidata) {
        melhores.add(candidata);
        melhores.sort(Comparator.comparingInt(Solucao::getPontuacao).reversed());
        while (melhores.size() > 5) {
            melhores.remove(melhores.size() - 1);
        }
    }
}
