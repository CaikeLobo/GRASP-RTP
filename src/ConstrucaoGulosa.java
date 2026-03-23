import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class ConstrucaoGulosa {
    private static class Candidato {
        private final int dia;
        private final int horario;
        private final int score;

        Candidato(int dia, int horario, int score) {
            this.dia = dia;
            this.horario = horario;
            this.score = score;
        }
    }

    private final Random random;

    public ConstrucaoGulosa(Random random) {
        this.random = random;
    }

    public Grade construir(InstanciaProblema instancia) {
        Grade grade = new Grade(instancia.getCursos());
        List<Disciplina> ordenadas = new ArrayList<>(instancia.getDisciplinas());
        ordenadas.sort(Comparator.comparingDouble((Disciplina d) -> dificuldade(d)).reversed());

        for (Disciplina disciplina : ordenadas) {
            for (int aula = 0; aula < disciplina.getAulasPorSemana(); aula++) {
                List<Candidato> candidatos = gerarCandidatos(grade, disciplina);
                if (candidatos.isEmpty()) {
                    return null;
                }

                candidatos.sort(Comparator.comparingInt((Candidato c) -> c.score).reversed());
                int tamanhoRcl = Math.min(5, candidatos.size());
                Candidato escolhido = candidatos.get(random.nextInt(tamanhoRcl));
                grade.setDisciplina(
                        disciplina.getCurso().getId(),
                        disciplina.getPeriodo().getNumero(),
                        escolhido.dia,
                        escolhido.horario,
                        disciplina);
            }
        }
        return grade;
    }

    private List<Candidato> gerarCandidatos(Grade grade, Disciplina disciplina) {
        List<Candidato> candidatos = new ArrayList<>();
        String cursoId = disciplina.getCurso().getId();
        int periodo = disciplina.getPeriodo().getNumero();
        int horariosDia = disciplina.getCurso().getHorariosPorDia();

        for (int dia = 0; dia < 5; dia++) {
            for (int horario = 0; horario < horariosDia; horario++) {
                if (!grade.isVazio(cursoId, periodo, dia, horario)) {
                    continue;
                }

                int horarioGlobal = disciplina.getCurso().getHorarioGlobal(horario);
                if (disciplina.getProfessorResponsavel().getPreferencia(dia, horarioGlobal) == 0) {
                    continue;
                }

                if (!semConflitoProfessor(grade, disciplina, dia, horario)) {
                    continue;
                }

                int score = scoreCandidato(grade, disciplina, dia, horario);
                candidatos.add(new Candidato(dia, horario, score));
            }
        }
        return candidatos;
    }

    private boolean semConflitoProfessor(Grade grade, Disciplina disciplina, int dia, int horario) {
        String professorId = disciplina.getProfessorResponsavel().getId();
        int horarioGlobalCandidato = disciplina.getCurso().getHorarioGlobal(horario);
        for (Grade.Alocacao alocacao : grade.getTodasAlocacoes()) {
            if (alocacao.getDia() != dia) {
                continue;
            }
            Disciplina alocada = alocacao.getDisciplina();
            int horarioGlobalAlocado = alocada.getCurso().getHorarioGlobal(alocacao.getHorario());
            if (horarioGlobalAlocado != horarioGlobalCandidato) {
                continue;
            }
            if (alocada.getProfessorResponsavel().getId().equals(professorId)
                    && !alocada.getId().equals(disciplina.getId())) {
                return false;
            }
        }
        return true;
    }

    private int scoreCandidato(Grade grade, Disciplina disciplina, int dia, int horario) {
        int score = 0;
        Disciplina[] linha = grade.getGradeCursoPeriodo(disciplina.getCurso().getId(), disciplina.getPeriodo().getNumero())[dia];
        int horarioGlobal = disciplina.getCurso().getHorarioGlobal(horario);
        int pref = disciplina.getProfessorResponsavel().getPreferencia(dia, horarioGlobal);
        if (pref == 2) {
            score += 20;
        }

        if (horario > 0 && linha[horario - 1] == disciplina) {
            score += 10;
        }
        if (horario < linha.length - 1 && linha[horario + 1] == disciplina) {
            score += 10;
        }

        boolean buracoEntreAulas = horario > 0 && horario < linha.length - 1
                && linha[horario - 1] != null
                && linha[horario + 1] != null;
        if (buracoEntreAulas) {
            score += 6;
        }

        int consecutivasEsquerda = 0;
        int h = horario - 1;
        while (h >= 0 && linha[h] == disciplina) {
            consecutivasEsquerda++;
            h--;
        }

        int consecutivasDireita = 0;
        h = horario + 1;
        while (h < linha.length && linha[h] == disciplina) {
            consecutivasDireita++;
            h++;
        }

        int bloco = consecutivasEsquerda + consecutivasDireita + 1;
        if (bloco >= 4) {
            score -= 15;
        }
        return score;
    }

    private double dificuldade(Disciplina disciplina) {
        int horariosDisponiveis = 0;
        int horariosDia = disciplina.getCurso().getHorariosPorDia();
        Professor professor = disciplina.getProfessorResponsavel();
        for (int dia = 0; dia < 5; dia++) {
            for (int horario = 0; horario < horariosDia; horario++) {
                int horarioGlobal = disciplina.getCurso().getHorarioGlobal(horario);
                if (professor.getPreferencia(dia, horarioGlobal) != 0) {
                    horariosDisponiveis++;
                }
            }
        }
        if (horariosDisponiveis == 0) {
            return Double.POSITIVE_INFINITY;
        }
        return ((double) disciplina.getAulasPorSemana()) / horariosDisponiveis;
    }
}