import java.nio.file.Paths;
import java.util.List;
import java.util.Random;

public class SimpleTests {
    private static int testesExecutados = 0;

    public static void main(String[] args) throws Exception {
        executar("Carregamento basico", SimpleTests::testeCarregamentoBasico);
        executar("Seed reproduzivel", SimpleTests::testeSeedReproduzivel);
        executar("Top solucoes validas", SimpleTests::testeTopSolucoesValidas);
        executar("Busca local nao piora", SimpleTests::testeBuscaLocalNaoPiora);

        System.out.printf("OK: %d testes executados com sucesso.%n", testesExecutados);
    }

    private static void testeCarregamentoBasico() throws Exception {
        InstanciaProblema instancia = new FileManager().carregarInstancia(Paths.get("data"));
        assertTrue(!instancia.getCursos().isEmpty(), "Cursos nao foram carregados");
        assertTrue(!instancia.getProfessores().isEmpty(), "Professores nao foram carregados");
        assertTrue(!instancia.getDisciplinas().isEmpty(), "Disciplinas nao foram carregadas");
    }

    private static void testeSeedReproduzivel() throws Exception {
        GRASP.Resultado r1 = executarGraspComSeed(42L, 8, 120, 150);
        GRASP.Resultado r2 = executarGraspComSeed(42L, 8, 120, 150);

        assertEquals(r1.getSolucoesValidas(), r2.getSolucoesValidas(), "Qtd de solucoes validas diferente");
        assertEquals(r1.getTopSolucoes().size(), r2.getTopSolucoes().size(), "Tamanho do top diferente");

        List<Solucao> top1 = r1.getTopSolucoes();
        List<Solucao> top2 = r2.getTopSolucoes();
        for (int i = 0; i < top1.size(); i++) {
            assertEquals(top1.get(i).getPontuacao(), top2.get(i).getPontuacao(),
                    "Pontuacao do top " + (i + 1) + " diferente");
            assertEquals(top1.get(i).getIteracao(), top2.get(i).getIteracao(),
                    "Iteracao do top " + (i + 1) + " diferente");
        }
    }

    private static void testeTopSolucoesValidas() throws Exception {
        InstanciaProblema instancia = new FileManager().carregarInstancia(Paths.get("data"));
        Avaliador avaliador = new Avaliador(new Avaliador.Pesos(20, 10, 10, 15, 5, 20));
        GRASP grasp = new GRASP(new Random(123L), 120, 150, new Avaliador.Pesos(20, 10, 10, 15, 5, 20));

        GRASP.Resultado resultado = grasp.executar(instancia, 10);
        for (Solucao solucao : resultado.getTopSolucoes()) {
            assertTrue(avaliador.isValida(solucao.getGrade(), instancia), "Top contem solucao invalida");
        }
    }

    private static void testeBuscaLocalNaoPiora() throws Exception {
        InstanciaProblema instancia = new FileManager().carregarInstancia(Paths.get("data"));
        Avaliador.Pesos pesos = new Avaliador.Pesos(20, 10, 10, 15, 5, 20);
        Avaliador avaliador = new Avaliador(pesos);
        Random randomConstrucao = new Random(777L);
        Grade construida = new ConstrucaoGulosa(randomConstrucao).construir(instancia);
        assertTrue(construida != null, "Construcao gulosa falhou na instancia de teste");

        int scoreInicial = avaliador.avaliar(construida, instancia);
        Grade melhorada = new BuscaLocal(new Random(777L), 120).melhorar(construida, instancia, avaliador, 100);
        int scoreFinal = avaliador.avaliar(melhorada, instancia);

        assertTrue(scoreFinal >= scoreInicial,
                "Busca local piorou a solucao: inicial=" + scoreInicial + " final=" + scoreFinal);
    }

    private static GRASP.Resultado executarGraspComSeed(long seed, int iteracoes, int semMelhora, int tentativasMove)
            throws Exception {
        InstanciaProblema instancia = new FileManager().carregarInstancia(Paths.get("data"));
        Avaliador.Pesos pesos = new Avaliador.Pesos(20, 10, 10, 15, 5, 20);
        GRASP grasp = new GRASP(new Random(seed), semMelhora, tentativasMove, pesos);
        return grasp.executar(instancia, iteracoes);
    }

    private static void executar(String nome, Teste teste) throws Exception {
        teste.executar();
        testesExecutados++;
        System.out.println("[OK] " + nome);
    }

    private static void assertTrue(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void assertEquals(int esperado, int atual, String mensagem) {
        if (esperado != atual) {
            throw new AssertionError(mensagem + " (esperado=" + esperado + ", atual=" + atual + ")");
        }
    }

    @FunctionalInterface
    private interface Teste {
        void executar() throws Exception;
    }
}
