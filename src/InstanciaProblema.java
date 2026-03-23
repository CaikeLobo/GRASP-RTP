import java.util.Collections;
import java.util.List;
import java.util.Map;

public class InstanciaProblema {
    private final Map<String, Professor> professores;
    private final Map<String, Curso> cursos;
    private final List<Disciplina> disciplinas;

    public InstanciaProblema(Map<String, Professor> professores, Map<String, Curso> cursos,
            List<Disciplina> disciplinas) {
        this.professores = professores;
        this.cursos = cursos;
        this.disciplinas = disciplinas;
    }

    public Map<String, Professor> getProfessores() {
        return Collections.unmodifiableMap(professores);
    }

    public Map<String, Curso> getCursos() {
        return Collections.unmodifiableMap(cursos);
    }

    public List<Disciplina> getDisciplinas() {
        return Collections.unmodifiableList(disciplinas);
    }
}