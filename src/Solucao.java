public class Solucao {
    private final Grade grade;
    private final int pontuacao;
    private final int iteracao;
    private final Avaliador.DetalhesPontuacao detalhesPontuacao;

    public Solucao(Grade grade, int pontuacao, int iteracao, Avaliador.DetalhesPontuacao detalhesPontuacao) {
        this.grade = grade;
        this.pontuacao = pontuacao;
        this.iteracao = iteracao;
        this.detalhesPontuacao = detalhesPontuacao;
    }

    public Grade getGrade() {
        return grade;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public int getIteracao() {
        return iteracao;
    }

    public Avaliador.DetalhesPontuacao getDetalhesPontuacao() {
        return detalhesPontuacao;
    }
}