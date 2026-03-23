public class Disciplina {
    private final String id;
    private final String nome;
    private final int aulasPorSemana;
    private final Periodo periodo;
    private final Professor professorResponsavel;
    private final Curso curso;

    public Disciplina(String id, String nome, int aulasPorSemana, Periodo periodo,
            Professor professorResponsavel, Curso curso) {
        this.id = id;
        this.nome = nome;
        this.aulasPorSemana = aulasPorSemana;
        this.periodo = periodo;
        this.professorResponsavel = professorResponsavel;
        this.curso = curso;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getAulasPorSemana() {
        return aulasPorSemana;
    }

    public Periodo getPeriodo() {
        return periodo;
    }

    public Professor getProfessorResponsavel() {
        return professorResponsavel;
    }

    public Curso getCurso() {
        return curso;
    }
}