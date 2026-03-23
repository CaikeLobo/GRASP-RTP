import java.util.Locale;

public class Curso {
    public enum Turno {
        MATUTINO(6),
        DIURNO(5),
        NOTURNO(5),
        INTEGRAL(16);

        private final int horariosPorDia;

        Turno(int horariosPorDia) {
            this.horariosPorDia = horariosPorDia;
        }

        public int getHorariosPorDia() {
            return horariosPorDia;
        }

        public static Turno fromString(String value) {
            String normalized = value.trim().toUpperCase(Locale.ROOT);
            return switch (normalized) {
                case "MATUTINO" -> MATUTINO;
                case "DIURNO" -> DIURNO;
                case "NOTURNO" -> NOTURNO;
                case "INTEGRAL" -> INTEGRAL;
                default -> throw new IllegalArgumentException("Turno invalido: " + value);
            };
        }
    }

    private final String id;
    private final String nome;
    private final Turno turno;

    public Curso(String id, String nome, Turno turno) {
        this.id = id;
        this.nome = nome;
        this.turno = turno;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Turno getTurno() {
        return turno;
    }

    public int getHorariosPorDia() {
        return turno.getHorariosPorDia();
    }

    public int getHorarioGlobal(int horarioLocal) {
        if (horarioLocal < 0 || horarioLocal >= getHorariosPorDia()) {
            throw new IllegalArgumentException("Horario local invalido para o turno " + turno + ": " + horarioLocal);
        }
        return switch (turno) {
            case MATUTINO -> horarioLocal;
            case DIURNO -> 6 + horarioLocal;
            case NOTURNO -> 11 + horarioLocal;
            case INTEGRAL -> horarioLocal;
        };
    }
}