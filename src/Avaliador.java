import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Avaliador {
    public static class DetalhesPontuacao {
        private boolean valida;
        private int pontuacaoTotal;
        private int qtdBonusPreferencia;
        private int pontosBonusPreferencia;
        private int qtdBonusDiaLivre;
        private int pontosBonusDiaLivre;
        private int qtdPenalidadeBuraco;
        private int pontosPenalidadeBuraco;
        private int qtdPenalidadeAulaSolitaria;
        private int pontosPenalidadeAulaSolitaria;
        private int qtdBonusBlocoCurto;
        private int pontosBonusBlocoCurto;
        private int qtdPenalidadeBlocoLongo;
        private int pontosPenalidadeBlocoLongo;

        public boolean isValida() {
            return valida;
        }

        public int getPontuacaoTotal() {
            return pontuacaoTotal;
        }

        public int getQtdBonusPreferencia() {
            return qtdBonusPreferencia;
        }

        public int getPontosBonusPreferencia() {
            return pontosBonusPreferencia;
        }

        public int getQtdBonusDiaLivre() {
            return qtdBonusDiaLivre;
        }

        public int getPontosBonusDiaLivre() {
            return pontosBonusDiaLivre;
        }

        public int getQtdPenalidadeBuraco() {
            return qtdPenalidadeBuraco;
        }

        public int getPontosPenalidadeBuraco() {
            return pontosPenalidadeBuraco;
        }

        public int getQtdPenalidadeAulaSolitaria() {
            return qtdPenalidadeAulaSolitaria;
        }

        public int getPontosPenalidadeAulaSolitaria() {
            return pontosPenalidadeAulaSolitaria;
        }

        public int getQtdBonusBlocoCurto() {
            return qtdBonusBlocoCurto;
        }

        public int getPontosBonusBlocoCurto() {
            return pontosBonusBlocoCurto;
        }

        public int getQtdPenalidadeBlocoLongo() {
            return qtdPenalidadeBlocoLongo;
        }

        public int getPontosPenalidadeBlocoLongo() {
            return pontosPenalidadeBlocoLongo;
        }

        private void registrarBonusPreferencia(int pontos) {
            qtdBonusPreferencia++;
            pontosBonusPreferencia += pontos;
            pontuacaoTotal += pontos;
        }

        private void registrarBonusDiaLivre(int pontos) {
            qtdBonusDiaLivre++;
            pontosBonusDiaLivre += pontos;
            pontuacaoTotal += pontos;
        }

        private void registrarPenalidadeBuraco(int pontos) {
            qtdPenalidadeBuraco++;
            pontosPenalidadeBuraco -= pontos;
            pontuacaoTotal -= pontos;
        }

        private void registrarPenalidadeAulaSolitaria(int pontos) {
            qtdPenalidadeAulaSolitaria++;
            pontosPenalidadeAulaSolitaria -= pontos;
            pontuacaoTotal -= pontos;
        }

        private void registrarBonusBlocoCurto(int pontos) {
            qtdBonusBlocoCurto++;
            pontosBonusBlocoCurto += pontos;
            pontuacaoTotal += pontos;
        }

        private void registrarPenalidadeBlocoLongo(int pontos) {
            qtdPenalidadeBlocoLongo++;
            pontosPenalidadeBlocoLongo -= pontos;
            pontuacaoTotal -= pontos;
        }
    }

    public static class Pesos {
        private final int penalidadeAulaSolitaria;
        private final int penalidadeBuraco;
        private final int penalidadeBlocoLongo;
        private final int bonusBlocoCurto;
        private final int bonusPreferencia;
        private final int bonusDiaLivre;

        public Pesos(int penalidadeAulaSolitaria,
                int penalidadeBuraco,
                int penalidadeBlocoLongo,
                int bonusBlocoCurto,
                int bonusPreferencia,
                int bonusDiaLivre) {
            this.penalidadeAulaSolitaria = penalidadeAulaSolitaria;
            this.penalidadeBuraco = penalidadeBuraco;
            this.penalidadeBlocoLongo = penalidadeBlocoLongo;
            this.bonusBlocoCurto = bonusBlocoCurto;
            this.bonusPreferencia = bonusPreferencia;
            this.bonusDiaLivre = bonusDiaLivre;
        }

        public int getPenalidadeAulaSolitaria() {
            return penalidadeAulaSolitaria;
        }

        public int getPenalidadeBuraco() {
            return penalidadeBuraco;
        }

        public int getPenalidadeBlocoLongo() {
            return penalidadeBlocoLongo;
        }

        public int getBonusBlocoCurto() {
            return bonusBlocoCurto;
        }

        public int getBonusPreferencia() {
            return bonusPreferencia;
        }

        public int getBonusDiaLivre() {
            return bonusDiaLivre;
        }
    }

    private static final Pesos PESOS_PADRAO = new Pesos(10, 10, 10, 15, 5, 10);
    private final Pesos pesos;

    public Avaliador() {
        this(PESOS_PADRAO);
    }

    public Avaliador(Pesos pesos) {
        this.pesos = pesos;
    }

    public boolean isValida(Grade grade, InstanciaProblema instancia) {
        if (!respeitaConflitoProfessor(grade)) {
            return false;
        }
        if (!respeitaPreferenciasObrigatorias(grade)) {
            return false;
        }
        return alocouTodasAsAulas(grade, instancia);
    }

    public int avaliar(Grade grade, InstanciaProblema instancia) {
        DetalhesPontuacao detalhes = avaliarDetalhado(grade, instancia);
        if (!detalhes.isValida()) {
            return Integer.MIN_VALUE;
        }

        return detalhes.getPontuacaoTotal();
    }

    public DetalhesPontuacao avaliarDetalhado(Grade grade, InstanciaProblema instancia) {
        DetalhesPontuacao detalhes = new DetalhesPontuacao();
        if (!isValida(grade, instancia)) {
            detalhes.valida = false;
            return detalhes;
        }
        detalhes.valida = true;

        List<Grade.Alocacao> alocacoes = grade.getTodasAlocacoes();
        for (Grade.Alocacao alocacao : alocacoes) {
            Disciplina disciplina = alocacao.getDisciplina();
            Professor professor = disciplina.getProfessorResponsavel();
            int horarioGlobal = disciplina.getCurso().getHorarioGlobal(alocacao.getHorario());
            if (professor.getPreferencia(alocacao.getDia(), horarioGlobal) == 2) {
                detalhes.registrarBonusPreferencia(pesos.getBonusPreferencia());
            }
        }

        for (Curso curso : grade.getCursos().values()) {
            for (int periodo = 1; periodo <= 8; periodo++) {
                Disciplina[][] tabela = grade.getGradeCursoPeriodo(curso.getId(), periodo);
                for (int dia = 0; dia < 5; dia++) {
                    if (isDiaLivre(tabela[dia])) {
                        detalhes.registrarBonusDiaLivre(pesos.getBonusDiaLivre());
                    }
                    avaliarDia(tabela[dia], detalhes);
                }
            }
        }

        return detalhes;
    }

    private boolean isDiaLivre(Disciplina[] linhaDia) {
        for (Disciplina disciplina : linhaDia) {
            if (disciplina != null) {
                return false;
            }
        }
        return true;
    }

    private void avaliarDia(Disciplina[] linhaDia, DetalhesPontuacao detalhes) {
        int primeiro = -1;
        int ultimo = -1;
        for (int i = 0; i < linhaDia.length; i++) {
            if (linhaDia[i] != null) {
                if (primeiro == -1) {
                    primeiro = i;
                }
                ultimo = i;
            }
        }

        if (primeiro == -1) {
            return;
        }

        for (int i = primeiro; i <= ultimo; i++) {
            if (linhaDia[i] == null) {
                detalhes.registrarPenalidadeBuraco(pesos.getPenalidadeBuraco());
            }
        }

        int i = primeiro;
        while (i <= ultimo) {
            if (linhaDia[i] == null) {
                i++;
                continue;
            }

            Disciplina disciplina = linhaDia[i];
            int inicio = i;
            while (i <= ultimo && linhaDia[i] == disciplina) {
                i++;
            }
            int tamanhoBloco = i - inicio;

            switch (tamanhoBloco) {
                case 1 -> detalhes.registrarPenalidadeAulaSolitaria(pesos.getPenalidadeAulaSolitaria());
                case 2, 3 -> detalhes.registrarBonusBlocoCurto(pesos.getBonusBlocoCurto());
                default -> detalhes.registrarPenalidadeBlocoLongo(pesos.getPenalidadeBlocoLongo());
            }
        }
    }

    private boolean alocouTodasAsAulas(Grade grade, InstanciaProblema instancia) {
        Map<Disciplina, Integer> contagem = grade.contarAulasPorDisciplina();
        for (Disciplina disciplina : instancia.getDisciplinas()) {
            int valor = contagem.getOrDefault(disciplina, 0);
            if (valor != disciplina.getAulasPorSemana()) {
                return false;
            }
        }
        return true;
    }

    private boolean respeitaPreferenciasObrigatorias(Grade grade) {
        for (Grade.Alocacao alocacao : grade.getTodasAlocacoes()) {
            Disciplina disciplina = alocacao.getDisciplina();
            int horarioGlobal = disciplina.getCurso().getHorarioGlobal(alocacao.getHorario());
            int preferencia = disciplina.getProfessorResponsavel()
                    .getPreferencia(alocacao.getDia(), horarioGlobal);
            if (preferencia == 0) {
                return false;
            }
        }
        return true;
    }

    private boolean respeitaConflitoProfessor(Grade grade) {
        Map<String, Map<String, String>> usoProfessor = new HashMap<>();
        for (Grade.Alocacao alocacao : grade.getTodasAlocacoes()) {
            Disciplina disciplina = alocacao.getDisciplina();
            int horarioGlobal = disciplina.getCurso().getHorarioGlobal(alocacao.getHorario());
            String slot = alocacao.getDia() + "#" + horarioGlobal;
            Map<String, String> professorParaDisciplina = usoProfessor.computeIfAbsent(slot, k -> new HashMap<>());
            String professorId = disciplina.getProfessorResponsavel().getId();
            String disciplinaEmUso = professorParaDisciplina.get(professorId);
            if (disciplinaEmUso == null) {
                professorParaDisciplina.put(professorId, disciplina.getId());
            } else if (!disciplinaEmUso.equals(disciplina.getId())) {
                return false;
            }
        }
        return true;
    }
}