import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Reserva {

    private static int seq = 1;
    private static final List<String> ESPACOS = new ArrayList<>(Arrays.asList(
            "Salao de Festas", "Quadra Esportiva", "Churrasqueira", "Sala de Reunioes"));
    private static final List<Reserva> AGENDA = new ArrayList<>();

    private int id;
    private String espaco;
    private String dataHora;
    private String status; // "Confirmada" ou "Cancelada"
    private Usuario morador;

    private Reserva(String espaco, String dataHora, Usuario morador) {
        this.id = seq++;
        this.espaco = espaco;
        this.dataHora = dataHora;
        this.status = "Confirmada";
        this.morador = morador;
    }

    // RU-04: verifica conflito e cria a reserva se o horario estiver livre
    public static Reserva criar(String espaco, String dataHora, Usuario morador) {
        if (!ESPACOS.contains(espaco)) {
            System.out.printf("  [X] Espaco \"%s\" nao existe.%n", espaco);
            return null;
        }
        for (Reserva r : AGENDA) {
            if (r.espaco.equals(espaco) && r.dataHora.equals(dataHora) && r.status.equals("Confirmada")) {
                System.out.printf("  [X] Conflito: \"%s\" em %s ja reservado por %s.%n", espaco, dataHora, r.morador.getNome());
                return null;
            }
        }
        Reserva nova = new Reserva(espaco, dataHora, morador);
        AGENDA.add(nova);
        System.out.printf("  [+] Reserva #%d confirmada: %-18s em %s  (por %s)%n", nova.id, espaco, dataHora, morador.getNome());
        return nova;
    }

    public void cancelar() {
        this.status = "Cancelada";
        System.out.printf("  [-] Reserva #%d cancelada: %-18s em %s  (por %s)%n", id, espaco, dataHora, morador.getNome());
    }

    public static void exibirAgenda() {
        System.out.println("  +------+----------------------+------------------+------------+-----------------+");
        System.out.println("  | ID   | Espaco               | Data/Hora        | Status     | Morador         |");
        System.out.println("  +------+----------------------+------------------+------------+-----------------+");
        for (Reserva r : AGENDA) {
            System.out.printf("  | #%-3d | %-20s | %-16s | %-10s | %-15s |%n",
                    r.id, r.espaco, r.dataHora, r.status, r.morador.getNome());
        }
        System.out.println("  +------+----------------------+------------------+------------+-----------------+");
    }

    public static List<String> getEspacos() { return ESPACOS; }
    public static List<Reserva> getAgenda() { return AGENDA; }

    public int getId() { return id; }
    public String getEspaco() { return espaco; }
    public String getDataHora() { return dataHora; }
    public String getStatus() { return status; }
    public Usuario getMorador() { return morador; }
}