import java.util.List;

public class Usuario {

    private static int seq = 1;

    private int id;
    private String nome;
    private String email;
    private String senha;
    private String cpf;
    private String endereco;
    private String tipo; // "MORADOR" ou "ADMIN"

    public Usuario(String nome, String email, String senha, String cpf, String endereco, String tipo) {
        this.id = seq++;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.cpf = cpf;
        this.endereco = endereco;
        this.tipo = tipo;
    }

    public boolean login(String email, String senha) {
        return this.email.equals(email) && this.senha.equals(senha);
    }

    // RU-02: morador registra uma ocorrência
    public Ocorrencia registrarOcorrencia(String descricao, String foto, List<Ocorrencia> repo) {
        verificarPerfil("MORADOR", "registrar ocorrencia");
        Ocorrencia oc = new Ocorrencia(descricao, foto, this);
        repo.add(oc);
        System.out.printf("  [+] Ocorrencia #%d registrada por %s: \"%s\"%n", oc.getId(), nome, descricao);
        return oc;
    }

    // RU-04: morador reserva um espaço
    public Reserva reservarEspaco(String espaco, String dataHora) {
        verificarPerfil("MORADOR", "reservar espaco");
        return Reserva.criar(espaco, dataHora, this);
    }

    // RU-01: admin publica um aviso
    public Aviso publicarAviso(String titulo, String conteudo, List<Aviso> repo) {
        verificarPerfil("ADMIN", "publicar aviso");
        Aviso a = new Aviso(titulo, conteudo);
        a.publicar(this);
        repo.add(a);
        return a;
    }

    // RU-03: admin atualiza o status de uma ocorrência
    public void atualizarStatus(Ocorrencia oc, String novoStatus) {
        verificarPerfil("ADMIN", "atualizar status");
        oc.atualizarStatus(novoStatus, this);
    }

    private void verificarPerfil(String esperado, String acao) {
        if (!this.tipo.equals(esperado)) {
            throw new IllegalStateException(nome + " nao tem permissao para: " + acao);
        }
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getEndereco() { return endereco; }
    public String getTipo() { return tipo; }

    @Override
    public String toString() {
        return String.format("[#%d %s | %s]", id, nome, tipo);
    }
}