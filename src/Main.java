import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;

public class Main {
    private static final int ITERACOES_PADRAO = 500;
    private static final int TENTATIVAS_SEM_MELHORA_PADRAO = 2500;
    private static final int TENTATIVAS_MOVE_PADRAO = 100;
    private static final int PENALIDADE_AULA_SOLITARIA_PADRAO = 20;
    private static final int PENALIDADE_BURACO_PADRAO = 10;
    private static final int PENALIDADE_BLOCO_LONGO_PADRAO = 10;
    private static final int BONUS_BLOCO_CURTO_PADRAO = 15;
    private static final int BONUS_PREFERENCIA_PADRAO = 5;
    private static final int BONUS_DIA_LIVRE_PADRAO = 20;

    public static void main(String[] args) {
        Path pastaDados = args.length > 0 ? Paths.get(args[0]) : Paths.get("data");
        Path arquivoSaida = args.length > 1 ? Paths.get(args[1]) : Paths.get("saida_grasp.txt");
        int iteracoes = parsePositivo(args, 2, ITERACOES_PADRAO, "iteracoes");
        int tentativasSemMelhora = parsePositivo(
                args,
                3,
                TENTATIVAS_SEM_MELHORA_PADRAO,
                "tentativasSemMelhoraBuscaLocal");
        int tentativasMove = parsePositivo(args, 4, TENTATIVAS_MOVE_PADRAO, "tentativasMove");
        int penalidadeAulaSolitaria = parseNaoNegativo(
            args,
            5,
            PENALIDADE_AULA_SOLITARIA_PADRAO,
            "penalidadeAulaSolitaria");
        int penalidadeBuraco = parseNaoNegativo(args, 6, PENALIDADE_BURACO_PADRAO, "penalidadeBuraco");
        int penalidadeBlocoLongo = parseNaoNegativo(
            args,
            7,
            PENALIDADE_BLOCO_LONGO_PADRAO,
            "penalidadeBlocoLongo");
        int bonusBlocoCurto = parseNaoNegativo(args, 8, BONUS_BLOCO_CURTO_PADRAO, "bonusBlocoCurto");
        int bonusPreferencia = parseNaoNegativo(args, 9, BONUS_PREFERENCIA_PADRAO, "bonusPreferencia");
        int bonusDiaLivre = parseNaoNegativo(args, 10, BONUS_DIA_LIVRE_PADRAO, "bonusDiaLivre");
        Long seed = parseLongOpcional(args, 11, "seed");
        Random random = seed == null ? new Random() : new Random(seed);

        FileManager fileManager = new FileManager();
        try {
            InstanciaProblema instancia = fileManager.carregarInstancia(pastaDados);
            if (instancia.getDisciplinas().isEmpty()) {
                System.err.println("Nenhuma disciplina valida foi carregada.");
                return;
            }

                Avaliador.Pesos pesosAvaliacao = new Avaliador.Pesos(
                    penalidadeAulaSolitaria,
                    penalidadeBuraco,
                    penalidadeBlocoLongo,
                    bonusBlocoCurto,
                    bonusPreferencia,
                    bonusDiaLivre);

                GRASP grasp = new GRASP(random, tentativasSemMelhora, tentativasMove, pesosAvaliacao);
            GRASP.Resultado resultado = grasp.executar(instancia, iteracoes);
            fileManager.salvarResultado(arquivoSaida, resultado);

            System.out.printf("Processamento concluido. Top %d salvo em %s%n",
                    resultado.getTopSolucoes().size(),
                    arquivoSaida.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            System.err.println("Falha na execucao: " + e.getMessage());
        }
    }

    private static int parsePositivo(String[] args, int index, int valorPadrao, String nomeParametro) {
        if (args.length <= index) {
            return valorPadrao;
        }
        try {
            int valor = Integer.parseInt(args[index]);
            if (valor <= 0) {
                throw new IllegalArgumentException();
            }
            return valor;
        } catch (RuntimeException e) {
            System.err.printf(
                    "Parametro '%s' invalido ('%s'). Usando padrao %d.%n",
                    nomeParametro,
                    args[index],
                    valorPadrao);
            return valorPadrao;
        }
    }

    private static int parseNaoNegativo(String[] args, int index, int valorPadrao, String nomeParametro) {
        if (args.length <= index) {
            return valorPadrao;
        }
        try {
            int valor = Integer.parseInt(args[index]);
            if (valor < 0) {
                throw new IllegalArgumentException();
            }
            return valor;
        } catch (RuntimeException e) {
            System.err.printf(
                    "Parametro '%s' invalido ('%s'). Usando padrao %d.%n",
                    nomeParametro,
                    args[index],
                    valorPadrao);
            return valorPadrao;
        }
    }

    private static Long parseLongOpcional(String[] args, int index, String nomeParametro) {
        if (args.length <= index || args[index] == null || args[index].trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(args[index]);
        } catch (RuntimeException e) {
            System.err.printf(
                    "Parametro '%s' invalido ('%s'). Usando aleatoriedade nao-deterministica.%n",
                    nomeParametro,
                    args[index]);
            return null;
        }
    }
}