import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Grade {
    public static class Alocacao {
        private final Disciplina disciplina;
        private final int dia;
        private final int horario;

        public Alocacao(Disciplina disciplina, int dia, int horario) {
            this.disciplina = disciplina;
            this.dia = dia;
            this.horario = horario;
        }

        public Disciplina getDisciplina() {
            return disciplina;
        }

        public int getDia() {
            return dia;
        }

        public int getHorario() {
            return horario;
        }
    }

    private final Map<String, Curso> cursos;
    private final Map<String, Disciplina[][]> gradePorCursoPeriodo;

    public Grade(Map<String, Curso> cursos) {
        this.cursos = new HashMap<>(cursos);
        this.gradePorCursoPeriodo = new HashMap<>();
        for (Curso curso : cursos.values()) {
            for (int periodo = 1; periodo <= 8; periodo++) {
                String chave = chave(curso.getId(), periodo);
                gradePorCursoPeriodo.put(chave, new Disciplina[5][curso.getHorariosPorDia()]);
            }
        }
    }

    public Grade cloneDeep() {
        Grade copia = new Grade(this.cursos);
        for (Map.Entry<String, Disciplina[][]> entry : gradePorCursoPeriodo.entrySet()) {
            Disciplina[][] origem = entry.getValue();
            Disciplina[][] destino = copia.gradePorCursoPeriodo.get(entry.getKey());
            for (int dia = 0; dia < 5; dia++) {
                System.arraycopy(origem[dia], 0, destino[dia], 0, origem[dia].length);
            }
        }
        return copia;
    }

    public Disciplina getDisciplina(String cursoId, int periodo, int dia, int horario) {
        return gradePorCursoPeriodo.get(chave(cursoId, periodo))[dia][horario];
    }

    public void setDisciplina(String cursoId, int periodo, int dia, int horario, Disciplina disciplina) {
        gradePorCursoPeriodo.get(chave(cursoId, periodo))[dia][horario] = disciplina;
    }

    public boolean isVazio(String cursoId, int periodo, int dia, int horario) {
        return getDisciplina(cursoId, periodo, dia, horario) == null;
    }

    public int getHorariosPorDia(String cursoId) {
        Curso curso = cursos.get(cursoId);
        return curso.getHorariosPorDia();
    }

    public Disciplina[][] getGradeCursoPeriodo(String cursoId, int periodo) {
        return gradePorCursoPeriodo.get(chave(cursoId, periodo));
    }

    public List<Alocacao> getTodasAlocacoes() {
        List<Alocacao> alocacoes = new ArrayList<>();
        for (Curso curso : cursos.values()) {
            for (int periodo = 1; periodo <= 8; periodo++) {
                Disciplina[][] tabela = getGradeCursoPeriodo(curso.getId(), periodo);
                for (int dia = 0; dia < 5; dia++) {
                    for (int horario = 0; horario < tabela[dia].length; horario++) {
                        Disciplina disciplina = tabela[dia][horario];
                        if (disciplina != null) {
                            alocacoes.add(new Alocacao(disciplina, dia, horario));
                        }
                    }
                }
            }
        }
        return alocacoes;
    }

    public Map<Disciplina, Integer> contarAulasPorDisciplina() {
        Map<Disciplina, Integer> contador = new HashMap<>();
        for (Alocacao alocacao : getTodasAlocacoes()) {
            contador.merge(alocacao.getDisciplina(), 1, Integer::sum);
        }
        return contador;
    }

    public Map<String, Curso> getCursos() {
        return cursos;
    }

    private String chave(String cursoId, int periodo) {
        return cursoId + "#" + periodo;
    }
}