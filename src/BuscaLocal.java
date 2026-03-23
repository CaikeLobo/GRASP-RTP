import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BuscaLocal {
    private static class Slot {
        private final int dia;
        private final int horario;

        private Slot(int dia, int horario) {
            this.dia = dia;
            this.horario = horario;
        }
    }

    private final Random random;
    private final int maxTentativasMove;

    public BuscaLocal(Random random, int maxTentativasMove) {
        this.random = random;
        this.maxTentativasMove = maxTentativasMove;
    }

    public Grade melhorar(Grade inicial, InstanciaProblema instancia, Avaliador avaliador, int tentativasSemMelhora) {
        Grade melhor = inicial.cloneDeep();
        int melhorScore = avaliador.avaliar(melhor, instancia);
        int semMelhora = 0;

        while (semMelhora < tentativasSemMelhora) {
            Grade vizinho = melhor.cloneDeep();
            boolean alterado = random.nextBoolean() ? tentarMove(vizinho) : tentarSwap(vizinho);
            if (!alterado || !avaliador.isValida(vizinho, instancia)) {
                semMelhora++;
                continue;
            }

            int scoreVizinho = avaliador.avaliar(vizinho, instancia);
            if (scoreVizinho > melhorScore) {
                melhor = vizinho;
                melhorScore = scoreVizinho;
                semMelhora = 0;
            } else {
                semMelhora++;
            }
        }

        return melhor;
    }

    private boolean tentarMove(Grade grade) {
        List<Grade.Alocacao> alocacoes = new ArrayList<>(grade.getTodasAlocacoes());
        if (alocacoes.isEmpty()) {
            return false;
        }

        Grade.Alocacao origem = alocacoes.get(random.nextInt(alocacoes.size()));
        Disciplina disciplina = origem.getDisciplina();
        String cursoId = disciplina.getCurso().getId();
        int periodo = disciplina.getPeriodo().getNumero();
        int horariosDia = disciplina.getCurso().getHorariosPorDia();
        List<Slot> destinosValidos = new ArrayList<>();

        for (int diaDestino = 0; diaDestino < 5; diaDestino++) {
            for (int horarioDestino = 0; horarioDestino < horariosDia; horarioDestino++) {
            if (!grade.isVazio(cursoId, periodo, diaDestino, horarioDestino)) {
                continue;
            }
                if (!respeitaPreferenciaObrigatoria(disciplina, diaDestino, horarioDestino)) {
                    continue;
                }
                if (!semConflitoProfessor(grade, disciplina, diaDestino, horarioDestino, origem)) {
                    continue;
                }
                destinosValidos.add(new Slot(diaDestino, horarioDestino));
            }
        }

        if (destinosValidos.isEmpty()) {
            return false;
        }

        int limite = Math.min(maxTentativasMove, destinosValidos.size());
        for (int tentativa = 0; tentativa < limite; tentativa++) {
            int indice = random.nextInt(destinosValidos.size());
            Slot destino = destinosValidos.remove(indice);

            grade.setDisciplina(cursoId, periodo, origem.getDia(), origem.getHorario(), null);
            grade.setDisciplina(cursoId, periodo, destino.dia, destino.horario, disciplina);
            return true;
        }
        return false;
    }

    private boolean tentarSwap(Grade grade) {
        List<Grade.Alocacao> alocacoes = new ArrayList<>(grade.getTodasAlocacoes());
        if (alocacoes.size() < 2) {
            return false;
        }

        Grade.Alocacao a = alocacoes.get(random.nextInt(alocacoes.size()));
        Disciplina da = a.getDisciplina();
        List<Grade.Alocacao> compativeis = new ArrayList<>();
        for (Grade.Alocacao b : alocacoes) {
            if (a == b) {
                continue;
            }
            Disciplina db = b.getDisciplina();
            if (!da.getCurso().getId().equals(db.getCurso().getId())
                    || da.getPeriodo().getNumero() != db.getPeriodo().getNumero()) {
                continue;
            }
            if (!respeitaPreferenciaObrigatoria(da, b.getDia(), b.getHorario())
                    || !respeitaPreferenciaObrigatoria(db, a.getDia(), a.getHorario())) {
                continue;
            }
            if (!semConflitoProfessor(grade, da, b.getDia(), b.getHorario(), a, b)
                    || !semConflitoProfessor(grade, db, a.getDia(), a.getHorario(), a, b)) {
                continue;
            }
            compativeis.add(b);
        }

        if (compativeis.isEmpty()) {
            return false;
        }

        Grade.Alocacao b = compativeis.get(random.nextInt(compativeis.size()));
        Disciplina db = b.getDisciplina();

        String cursoId = da.getCurso().getId();
        int periodo = da.getPeriodo().getNumero();
        grade.setDisciplina(cursoId, periodo, a.getDia(), a.getHorario(), db);
        grade.setDisciplina(cursoId, periodo, b.getDia(), b.getHorario(), da);
        return true;
    }

    private boolean respeitaPreferenciaObrigatoria(Disciplina disciplina, int dia, int horarioLocal) {
        int horarioGlobal = disciplina.getCurso().getHorarioGlobal(horarioLocal);
        return disciplina.getProfessorResponsavel().getPreferencia(dia, horarioGlobal) != 0;
    }

    private boolean semConflitoProfessor(
            Grade grade,
            Disciplina disciplina,
            int diaDestino,
            int horarioDestino,
            Grade.Alocacao... ignorar) {
        String professorId = disciplina.getProfessorResponsavel().getId();
        int horarioGlobalDestino = disciplina.getCurso().getHorarioGlobal(horarioDestino);

        for (Grade.Alocacao alocacao : grade.getTodasAlocacoes()) {
            if (alocacao.getDia() != diaDestino) {
                continue;
            }
            boolean alocacaoIgnorada = false;
            for (Grade.Alocacao ign : ignorar) {
                if (ign == alocacao) {
                    alocacaoIgnorada = true;
                    break;
                }
            }
            if (alocacaoIgnorada) {
                continue;
            }

            Disciplina alocada = alocacao.getDisciplina();
            int horarioGlobalAlocado = alocada.getCurso().getHorarioGlobal(alocacao.getHorario());
            if (horarioGlobalAlocado != horarioGlobalDestino) {
                continue;
            }
            if (alocada.getProfessorResponsavel().getId().equals(professorId)
                    && !alocada.getId().equals(disciplina.getId())) {
                return false;
            }
        }
        return true;
    }
}