import java.time.LocalDate;

public class Aviso {

    private static int seq = 1;

    private int id;
    private String titulo;
    private String conteudo;
    private LocalDate dataPublicacao;
    private String autorNome;

    public Aviso(String titulo, String conteudo) {
        this.id = seq++;
        this.titulo = titulo;
        this.conteudo = conteudo;
    }

    // RU-01: marca o aviso como publicado
    public void publicar(Usuario admin) {
        this.dataPublicacao = LocalDate.now();
        this.autorNome = admin.getNome();
        System.out.printf("  [+] Aviso #%d publicado por %s: \"%s\"%n", id, autorNome, titulo);
    }

    // RU-01: exibe o conteudo completo do aviso
    public void visualizar() {
        System.out.println("  +--------------------------------------------------+");
        System.out.printf( "  | #%-3d  %s%n", id, titulo);
        System.out.printf( "  | %s%n", conteudo);
        System.out.printf( "  | Publicado em %s por %s%n", dataPublicacao, autorNome);
        System.out.println("  +--------------------------------------------------+");
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
}