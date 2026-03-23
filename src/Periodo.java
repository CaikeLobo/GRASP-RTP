public class Periodo {
    private final int numero;

    public Periodo(int numero) {
        if (numero < 1 || numero > 8) {
            throw new IllegalArgumentException("Periodo deve estar entre 1 e 8");
        }
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }
}