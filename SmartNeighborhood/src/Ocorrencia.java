import java.time.LocalDate;

public class Ocorrencia {

    private static int seq = 1;

    private int id;
    private String descricao;
    private String foto;
    private String status;
    private LocalDate dataCriacao;
    private Usuario morador;

    public Ocorrencia(String descricao, String foto, Usuario morador) {
        this.id = seq++;
        this.descricao = descricao;
        this.foto = foto;
        this.status = "Aberta";
        this.dataCriacao = LocalDate.now();
        this.morador = morador;
    }

    // RU-03: atualiza o status e notifica o morador
    public void atualizarStatus(String novoStatus, Usuario admin) {
        String anterior = this.status;
        this.status = novoStatus;
        System.out.printf("  [~] Ocorrencia #%d: %s -> %s  (admin: %s)%n", id, anterior, status, admin.getNome());
        notificar();
    }

    public void notificar() {
        System.out.printf("  [!] Notif. para %s: ocorrencia #%d esta \"%s\"%n", morador.getNome(), id, status);
    }

    public int getId() { return id; }
    public String getStatus() { return status; }
    public String getDescricao() { return descricao; }
    public Usuario getMorador() { return morador; }

    @Override
    public String toString() {
        return String.format("  | #%-3d | %-40s | %-13s | %s |", id, descricao, status, dataCriacao);
    }
}