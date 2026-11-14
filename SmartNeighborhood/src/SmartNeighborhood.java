import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SmartNeighborhood {

    static final List<Aviso> avisos = new ArrayList<>();
    static final List<Ocorrencia> ocorrencias = new ArrayList<>();
    static final List<Usuario> usuarios = new ArrayList<>();
    static final Scanner sc = new Scanner(System.in);

    static Usuario sessao = null;

    static final String[] STATUS_OPCOES = {"Aberta", "Em Analise", "Em Execucao", "Resolvida"};

    public static void main(String[] args) {
        usuarios.add(new Usuario("Cubinho CumMaster",    "cubo@bairro.com",   "adm1", "000.000.000-00", null,                 "ADMIN"));
        usuarios.add(new Usuario("Carlos Shine", "carlos@email.com", "1234", "111.111.111-11", "Rua das Flores, 10", "MORADOR"));
        usuarios.add(new Usuario("Alex Aquele",   "alex@email.com",  "5678", "222.222.222-22", "Av. Principal, 45",  "MORADOR"));

        System.out.println("\n  SMART NEIGHBORHOOD v1.0");
        System.out.println("  Aplicativo de Comunidade de Bairro\n");

        while (true) {
            if (sessao == null) {
                telaLogin();
            } else if (sessao.getTipo().equals("ADMIN")) {
                menuAdmin();
            } else {
                menuMorador();
            }
        }
    }

    static void telaLogin() {
        System.out.println("Selecione o usuario:");
        for (int i = 0; i < usuarios.size(); i++) {
            System.out.printf("  %d. %s [%s]%n", i + 1, usuarios.get(i).getNome(), usuarios.get(i).getTipo());
        }
        System.out.println("  0. Sair");
        System.out.print("Opcao: ");

        int op = lerInt();
        if (op == 0) encerrar();
        if (op >= 1 && op <= usuarios.size()) {
            sessao = usuarios.get(op - 1);
            System.out.printf("Bem-vindo, %s!%n%n", sessao.getNome());
        } else {
            System.out.println("Opcao invalida.\n");
        }
    }

    static void menuAdmin() {
        System.out.printf("-- ADMIN: %s --%n", sessao.getNome());
        System.out.println("  1. Publicar aviso");
        System.out.println("  2. Listar avisos");
        System.out.println("  3. Listar ocorrencias");
        System.out.println("  4. Atualizar status de ocorrencia");
        System.out.println("  5. Ver agenda de reservas");
        System.out.println("  6. Trocar usuario");
        System.out.println("  0. Sair");
        System.out.print("Opcao: ");

        switch (lerInt()) {
            case 1 -> acaoPublicarAviso();
            case 2 -> acaoListarAvisos();
            case 3 -> acaoListarOcorrencias(false);
            case 4 -> acaoAtualizarStatus();
            case 5 -> Reserva.exibirAgenda();
            case 6 -> sessao = null;
            case 0 -> encerrar();
            default -> System.out.println("Opcao invalida.");
        }
        System.out.println();
    }

    static void menuMorador() {
        System.out.printf("-- MORADOR: %s --%n", sessao.getNome());
        System.out.println("  1. Ver avisos");
        System.out.println("  2. Registrar ocorrencia");
        System.out.println("  3. Ver minhas ocorrencias");
        System.out.println("  4. Reservar espaco");
        System.out.println("  5. Ver agenda de reservas");
        System.out.println("  6. Cancelar reserva");
        System.out.println("  7. Trocar usuario");
        System.out.println("  0. Sair");
        System.out.print("Opcao: ");

        switch (lerInt()) {
            case 1 -> acaoListarAvisos();
            case 2 -> acaoRegistrarOcorrencia();
            case 3 -> acaoListarOcorrencias(true);
            case 4 -> acaoReservarEspaco();
            case 5 -> Reserva.exibirAgenda();
            case 6 -> acaoCancelarReserva();
            case 7 -> sessao = null;
            case 0 -> encerrar();
            default -> System.out.println("Opcao invalida.");
        }
        System.out.println();
    }

    static void acaoPublicarAviso() {
        System.out.print("Titulo  : ");
        String titulo = lerLinha();
        System.out.print("Conteudo: ");
        String conteudo = lerLinha();
        if (titulo.isBlank()) { System.out.println("Titulo nao pode ser vazio."); return; }
        sessao.publicarAviso(titulo, conteudo.isBlank() ? "(sem conteudo)" : conteudo, avisos);
    }

    static void acaoListarAvisos() {
        if (avisos.isEmpty()) { System.out.println("Nenhum aviso publicado ainda."); return; }
        avisos.forEach(Aviso::visualizar);
    }

    static void acaoRegistrarOcorrencia() {
        System.out.print("Descricao: ");
        String descricao = lerLinha();
        System.out.print("Foto (Enter para nenhuma): ");
        String foto = lerLinha();
        if (descricao.isBlank()) { System.out.println("Descricao nao pode ser vazia."); return; }
        sessao.registrarOcorrencia(descricao, foto.isBlank() ? null : foto, ocorrencias);
    }

    static void acaoListarOcorrencias(boolean apenasMinhas) {
        List<Ocorrencia> lista = new ArrayList<>();
        for (Ocorrencia oc : ocorrencias) {
            if (!apenasMinhas || oc.getMorador().getId() == sessao.getId())
                lista.add(oc);
        }
        if (lista.isEmpty()) { System.out.println("Nenhuma ocorrencia encontrada."); return; }
        System.out.println("  | ID  | Descricao                                | Status        | Data       |");
        lista.forEach(System.out::println);
    }

    static void acaoAtualizarStatus() {
        acaoListarOcorrencias(false);
        if (ocorrencias.isEmpty()) return;

        System.out.print("ID da ocorrencia: ");
        int id = lerInt();
        Ocorrencia alvo = buscarOcorrencia(id);
        if (alvo == null) { System.out.println("Ocorrencia #" + id + " nao encontrada."); return; }

        System.out.println("Novo status:");
        for (int i = 0; i < STATUS_OPCOES.length; i++)
            System.out.printf("  %d. %s%n", i + 1, STATUS_OPCOES[i]);
        System.out.print("Opcao: ");
        int op = lerInt();
        if (op < 1 || op > STATUS_OPCOES.length) { System.out.println("Opcao invalida."); return; }

        sessao.atualizarStatus(alvo, STATUS_OPCOES[op - 1]);
    }

    static void acaoReservarEspaco() {
        List<String> espacos = Reserva.getEspacos();
        System.out.println("Espacos disponiveis:");
        for (int i = 0; i < espacos.size(); i++)
            System.out.printf("  %d. %s%n", i + 1, espacos.get(i));
        System.out.print("Espaco (numero): ");
        int op = lerInt();
        if (op < 1 || op > espacos.size()) { System.out.println("Opcao invalida."); return; }

        System.out.print("Data e hora (dd/MM/yyyy HH:mm): ");
        String dataHora = lerLinha();
        if (dataHora.isBlank()) { System.out.println("Data/hora nao pode ser vazia."); return; }

        sessao.reservarEspaco(espacos.get(op - 1), dataHora);
    }

    static void acaoCancelarReserva() {
        List<Reserva> minhas = new ArrayList<>();
        for (Reserva r : Reserva.getAgenda())
            if (r.getStatus().equals("Confirmada") && r.getMorador().getId() == sessao.getId())
                minhas.add(r);

        if (minhas.isEmpty()) { System.out.println("Voce nao tem reservas ativas."); return; }

        System.out.println("Suas reservas ativas:");
        for (Reserva r : minhas)
            System.out.printf("  #%d  %-20s  %s%n", r.getId(), r.getEspaco(), r.getDataHora());

        System.out.print("ID da reserva: ");
        int id = lerInt();
        Reserva alvo = null;
        for (Reserva r : minhas)
            if (r.getId() == id) { alvo = r; break; }

        if (alvo == null) { System.out.println("Reserva #" + id + " nao encontrada ou nao pertence a voce."); return; }
        alvo.cancelar();
    }

    static Ocorrencia buscarOcorrencia(int id) {
        for (Ocorrencia oc : ocorrencias)
            if (oc.getId() == id) return oc;
        return null;
    }

    static int lerInt() {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    static String lerLinha() {
        return sc.nextLine().trim();
    }

    static void encerrar() {
        System.out.println("Encerrando. Ate logo!");
        sc.close();
        System.exit(0);
    }
}