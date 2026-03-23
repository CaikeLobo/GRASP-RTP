import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class FileManager {
    public InstanciaProblema carregarInstancia(Path pastaDados) throws IOException {
        Map<String, Professor> professores = carregarProfessores(pastaDados.resolve("professores.txt"));
        Map<String, Curso> cursos = carregarCursos(pastaDados.resolve("cursos.txt"));
        List<Disciplina> disciplinas = carregarDisciplinas(
                pastaDados.resolve("disciplinas.txt"),
                professores,
                cursos);
        carregarPreferencias(pastaDados.resolve("preferencias_professor.txt"), professores);
        return new InstanciaProblema(professores, cursos, disciplinas);
    }

    public void salvarResultado(Path arquivoSaida, GRASP.Resultado resultado) throws IOException {
        salvarResultadoBase(
                arquivoSaida,
                "=== Resultado GRASP ===",
                resultado.getIteracoes(),
                resultado.getSolucoesValidas(),
                resultado.getTempoTotalMs(),
                resultado.getTopSolucoes());
    }

    public void salvarResultadoGuloso(Path arquivoSaida, Guloso.Resultado resultado) throws IOException {
        salvarResultadoBase(
                arquivoSaida,
                "=== Resultado Guloso ===",
                resultado.getIteracoes(),
                resultado.getSolucoesValidas(),
                resultado.getTempoTotalMs(),
                resultado.getTopSolucoes());
    }

    private void salvarResultadoBase(
            Path arquivoSaida,
            String titulo,
            int iteracoes,
            int solucoesValidas,
            long tempoTotalMs,
            List<Solucao> top) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(titulo).append("\n");
        sb.append("Iteracoes: ").append(iteracoes).append("\n");
        sb.append("Solucoes validas: ").append(solucoesValidas).append("\n");
        sb.append("Tempo total (ms): ").append(tempoTotalMs).append("\n\n");

        for (int i = 0; i < top.size(); i++) {
            Solucao solucao = top.get(i);
            sb.append("--- Top ").append(i + 1).append(" ---\n");
            sb.append("Iteracao: ").append(solucao.getIteracao()).append("\n");
            sb.append("Pontuacao: ").append(solucao.getPontuacao()).append("\n");
            sb.append(formatarDetalhesPontuacao(solucao.getDetalhesPontuacao()));
            sb.append(formatarGrade(solucao.getGrade()));
            sb.append("\n");
        }

        Files.writeString(arquivoSaida, sb.toString(), StandardCharsets.UTF_8);
    }

    private String formatarGrade(Grade grade) {
        StringBuilder sb = new StringBuilder();
        for (Curso curso : grade.getCursos().values()) {
            sb.append("Curso ").append(curso.getId()).append(" - ").append(curso.getNome()).append("\n");
            for (int periodo = 1; periodo <= 8; periodo++) {
                sb.append("  Periodo ").append(periodo).append("\n");
                Disciplina[][] tabela = grade.getGradeCursoPeriodo(curso.getId(), periodo);
                for (int dia = 0; dia < 5; dia++) {
                    sb.append("    Dia ").append(dia).append(": ");
                    for (int horario = 0; horario < tabela[dia].length; horario++) {
                        Disciplina d = tabela[dia][horario];
                        String rotulo = (d == null) ? "--" : d.getId();
                        sb.append(rotulo);
                        if (horario < tabela[dia].length - 1) {
                            sb.append(" | ");
                        }
                    }
                    sb.append("\n");
                }
            }
        }
        return sb.toString();
    }

        private String formatarDetalhesPontuacao(Avaliador.DetalhesPontuacao detalhes) {
        StringBuilder sb = new StringBuilder();
        sb.append("Triggers de pontuacao:\n");
        sb.append("  Bonus preferencia professor (valor 2): qtd=")
            .append(detalhes.getQtdBonusPreferencia())
            .append(", pontos=")
            .append(detalhes.getPontosBonusPreferencia())
            .append("\n");
        sb.append("  Bonus dia livre: qtd=")
            .append(detalhes.getQtdBonusDiaLivre())
            .append(", pontos=")
            .append(detalhes.getPontosBonusDiaLivre())
            .append("\n");
        sb.append("  Penalidade buraco: qtd=")
            .append(detalhes.getQtdPenalidadeBuraco())
            .append(", pontos=")
            .append(detalhes.getPontosPenalidadeBuraco())
            .append("\n");
        sb.append("  Penalidade aula solitaria: qtd=")
            .append(detalhes.getQtdPenalidadeAulaSolitaria())
            .append(", pontos=")
            .append(detalhes.getPontosPenalidadeAulaSolitaria())
            .append("\n");
        sb.append("  Bonus bloco curto (2 ou 3): qtd=")
            .append(detalhes.getQtdBonusBlocoCurto())
            .append(", pontos=")
            .append(detalhes.getPontosBonusBlocoCurto())
            .append("\n");
        sb.append("  Penalidade bloco longo (4+): qtd=")
            .append(detalhes.getQtdPenalidadeBlocoLongo())
            .append(", pontos=")
            .append(detalhes.getPontosPenalidadeBlocoLongo())
            .append("\n");
        sb.append("\n");
        return sb.toString();
        }

    private Map<String, Professor> carregarProfessores(Path arquivo) throws IOException {
        Map<String, Professor> professores = new LinkedHashMap<>();
        if (!Files.exists(arquivo)) {
            throw new IOException("Arquivo nao encontrado: " + arquivo);
        }

        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            if (deveIgnorarLinha(linha)) {
                continue;
            }
            String[] partes = linha.split(";");
            if (partes.length != 2) {
                System.err.printf("Erro em professores.txt linha %d: formato invalido%n", i + 1);
                continue;
            }
            String id = partes[0].trim();
            String nome = partes[1].trim();
            if (id.isEmpty() || nome.isEmpty()) {
                System.err.printf("Erro em professores.txt linha %d: campos vazios%n", i + 1);
                continue;
            }
            professores.put(id, new Professor(id, nome));
        }
        return professores;
    }

    private Map<String, Curso> carregarCursos(Path arquivo) throws IOException {
        Map<String, Curso> cursos = new LinkedHashMap<>();
        if (!Files.exists(arquivo)) {
            throw new IOException("Arquivo nao encontrado: " + arquivo);
        }

        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            if (deveIgnorarLinha(linha)) {
                continue;
            }
            String[] partes = linha.split(";");
            if (partes.length != 3) {
                System.err.printf("Erro em cursos.txt linha %d: formato invalido%n", i + 1);
                continue;
            }
            String id = partes[0].trim();
            String nome = partes[1].trim();
            String turno = partes[2].trim();
            try {
                cursos.put(id, new Curso(id, nome, Curso.Turno.fromString(turno)));
            } catch (IllegalArgumentException e) {
                System.err.printf("Erro em cursos.txt linha %d: %s%n", i + 1, e.getMessage());
            }
        }
        return cursos;
    }

    private List<Disciplina> carregarDisciplinas(Path arquivo,
            Map<String, Professor> professores,
            Map<String, Curso> cursos) throws IOException {
        List<Disciplina> disciplinas = new ArrayList<>();
        if (!Files.exists(arquivo)) {
            throw new IOException("Arquivo nao encontrado: " + arquivo);
        }

        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            if (deveIgnorarLinha(linha)) {
                continue;
            }

            String[] partes = linha.split(";");
            if (partes.length != 6) {
                System.err.printf("Erro em disciplinas.txt linha %d: formato invalido%n", i + 1);
                continue;
            }

            String id = partes[0].trim();
            String nome = partes[1].trim();
            String aulasPorSemanaStr = partes[2].trim();
            String periodoStr = partes[3].trim();
            String professorId = partes[4].trim();
            String cursoId = partes[5].trim();

            Professor professor = professores.get(professorId);
            Curso curso = cursos.get(cursoId);
            if (professor == null) {
                System.err.printf("Erro em disciplinas.txt linha %d: professor %s nao encontrado%n", i + 1, professorId);
                continue;
            }
            if (curso == null) {
                System.err.printf("Erro em disciplinas.txt linha %d: curso %s nao encontrado%n", i + 1, cursoId);
                continue;
            }

            try {
                int aulasPorSemana = Integer.parseInt(aulasPorSemanaStr);
                int periodoNumero = Integer.parseInt(periodoStr);
                if (aulasPorSemana <= 0) {
                    throw new IllegalArgumentException("aulasPorSemana deve ser > 0");
                }
                Periodo periodo = new Periodo(periodoNumero);
                disciplinas.add(new Disciplina(id, nome, aulasPorSemana, periodo, professor, curso));
            } catch (IllegalArgumentException e) {
                System.err.printf("Erro em disciplinas.txt linha %d: %s%n", i + 1, e.getMessage());
            }
        }

        return disciplinas;
    }

    private void carregarPreferencias(Path arquivo, Map<String, Professor> professores) throws IOException {
        if (!Files.exists(arquivo)) {
            throw new IOException("Arquivo nao encontrado: " + arquivo);
        }

        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            if (deveIgnorarLinha(linha)) {
                continue;
            }
            String[] partes = linha.split(";");
            if (partes.length != 4) {
                System.err.printf("Erro em preferencias_professor.txt linha %d: formato invalido%n", i + 1);
                continue;
            }

            String professorId = partes[0].trim();
            Professor professor = professores.get(professorId);
            if (professor == null) {
                System.err.printf("Erro em preferencias_professor.txt linha %d: professor %s nao encontrado%n", i + 1,
                        professorId);
                continue;
            }

            try {
                int dia = Integer.parseInt(partes[1].trim());
                int horario = Integer.parseInt(partes[2].trim());
                int valor = Integer.parseInt(partes[3].trim());
                if (dia < 0 || dia > 4) {
                    throw new IllegalArgumentException("dia deve estar entre 0 e 4");
                }
                if (horario < 0 || horario > 15) {
                    throw new IllegalArgumentException("horario deve estar entre 0 e 15");
                }
                if (valor < 0 || valor > 2) {
                    throw new IllegalArgumentException("valor de preferencia deve estar entre 0 e 2");
                }
                professor.setPreferencia(dia, horario, valor);
            } catch (IllegalArgumentException e) {
                System.err.printf("Erro em preferencias_professor.txt linha %d: %s%n", i + 1, e.getMessage());
            }
        }
    }

    private boolean deveIgnorarLinha(String linha) {
        return linha.isEmpty() || linha.startsWith("#") || linha.startsWith("//");
    }
}