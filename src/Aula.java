public class Aula {
    private final Disciplina disciplina;
    private final int dia;
    private final int horario;

    public Aula(Disciplina disciplina, int dia, int horario) {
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