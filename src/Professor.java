import java.util.Arrays;

public class Professor {
    private final String id;
    private final String nome;
    private final int[][] preferencias;

    public Professor(String id, String nome) {
        this.id = id;
        this.nome = nome;
        this.preferencias = new int[5][16];
        for (int dia = 0; dia < 5; dia++) {
            Arrays.fill(this.preferencias[dia], 1);
        }
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public int getPreferencia(int dia, int horario) {
        return preferencias[dia][horario];
    }

    public void setPreferencia(int dia, int horario, int valor) {
        preferencias[dia][horario] = valor;
    }
}