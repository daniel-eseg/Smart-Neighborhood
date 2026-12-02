package br.com.smartneighborhood.web.config;

import br.com.smartneighborhood.web.model.Aviso;
import br.com.smartneighborhood.web.model.CategoriaOcorrencia;
import br.com.smartneighborhood.web.model.Enquete;
import br.com.smartneighborhood.web.model.Espaco;
import br.com.smartneighborhood.web.model.Ocorrencia;
import br.com.smartneighborhood.web.model.Perfil;
import br.com.smartneighborhood.web.model.Reserva;
import br.com.smartneighborhood.web.model.StatusConta;
import br.com.smartneighborhood.web.model.StatusOcorrencia;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.repository.AvisoRepository;
import br.com.smartneighborhood.web.repository.EnqueteRepository;
import br.com.smartneighborhood.web.repository.EspacoRepository;
import br.com.smartneighborhood.web.repository.OcorrenciaRepository;
import br.com.smartneighborhood.web.repository.ReservaRepository;
import br.com.smartneighborhood.web.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Popula o banco na primeira execução (banco vazio), para a aplicação já abrir com conteúdo.
 * Os nomes e e-mails são os mesmos usados nas Sprints 05 e 07.
 *
 * - O administrador é sempre criado (senha em smartneighborhood.senha-admin / SN_SENHA_ADMIN).
 * - Moderador, moradores, avisos, ocorrências, reserva e enquete de exemplo só são criados
 *   se smartneighborhood.senha-demo (SN_SENHA_DEMO) estiver preenchida.
 * - Os espaços comuns são sempre criados.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);

    public static final String EMAIL_ADMIN = "admin@bairro.com";
    public static final String EMAIL_MODERADOR = "moderador@bairro.com";
    public static final String EMAIL_CARLOS = "carlos@email.com";
    public static final String EMAIL_ALEX = "alex@email.com";
    public static final String EMAIL_PENDENTE = "maria@email.com";

    private final UsuarioRepository usuarioRepository;
    private final EspacoRepository espacoRepository;
    private final AvisoRepository avisoRepository;
    private final OcorrenciaRepository ocorrenciaRepository;
    private final ReservaRepository reservaRepository;
    private final EnqueteRepository enqueteRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final String senhaAdmin;
    private final String senhaDemo;

    public DadosIniciais(UsuarioRepository usuarioRepository, EspacoRepository espacoRepository,
                         AvisoRepository avisoRepository, OcorrenciaRepository ocorrenciaRepository,
                         ReservaRepository reservaRepository, EnqueteRepository enqueteRepository,
                         PasswordEncoder passwordEncoder, Clock clock,
                         @Value("${smartneighborhood.senha-admin}") String senhaAdmin,
                         @Value("${smartneighborhood.senha-demo:}") String senhaDemo) {
        this.usuarioRepository = usuarioRepository;
        this.espacoRepository = espacoRepository;
        this.avisoRepository = avisoRepository;
        this.ocorrenciaRepository = ocorrenciaRepository;
        this.reservaRepository = reservaRepository;
        this.enqueteRepository = enqueteRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.senhaAdmin = senhaAdmin;
        this.senhaDemo = senhaDemo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (espacoRepository.count() == 0) {
            espacoRepository.save(new Espaco("Salão de Festas", "Salão com cozinha e banheiros", 80));
            espacoRepository.save(new Espaco("Quadra Esportiva", "Quadra poliesportiva coberta", 30));
            espacoRepository.save(new Espaco("Churrasqueira", "Área de churrasco com mesas", 25));
            espacoRepository.save(new Espaco("Sala de Reuniões", "Sala com projetor para assembleias", 15));
        }
        if (usuarioRepository.count() > 0) {
            return;
        }
        if (senhaAdmin == null || senhaAdmin.isBlank()) {
            throw new IllegalStateException("Defina a senha do administrador (variável SN_SENHA_ADMIN)");
        }

        LocalDateTime agora = LocalDateTime.now(clock);
        Usuario admin = usuario("Administrador do Bairro", EMAIL_ADMIN, senhaAdmin, Perfil.ADMIN, StatusConta.ATIVA, null, agora);
        log.info("Administrador criado: {}", EMAIL_ADMIN);

        if (senhaDemo == null || senhaDemo.isBlank()) {
            return;
        }
        Usuario moderador = usuario("Moderadora Ana", EMAIL_MODERADOR, senhaDemo, Perfil.MODERADOR, StatusConta.ATIVA, null, agora);
        Usuario carlos = usuario("Carlos Shine", EMAIL_CARLOS, senhaDemo, Perfil.MORADOR, StatusConta.ATIVA, "Rua das Flores, 10", agora);
        usuario("Alex Aquele", EMAIL_ALEX, senhaDemo, Perfil.MORADOR, StatusConta.ATIVA, "Av. Principal, 45", agora);
        usuario("Maria Souza", EMAIL_PENDENTE, senhaDemo, Perfil.MORADOR, StatusConta.PENDENTE, "Rua das Palmeiras, 7", agora);

        avisoRepository.save(new Aviso("Bem-vindo ao Smart Neighborhood",
                "Aqui você acompanha os avisos da administração, registra ocorrências, reserva os espaços comuns e participa das enquetes do bairro.",
                false, admin, agora.minusDays(2)));
        avisoRepository.save(new Aviso("Manutenção da iluminação na Rua das Flores",
                "A prefeitura fará a troca das lâmpadas na próxima segunda-feira, das 8h às 12h.",
                true, moderador, agora.minusDays(1)));

        Ocorrencia buraco = new Ocorrencia("Buraco na via", "Buraco grande em frente ao número 120, perigoso para motos.",
                "Av. Principal, 120", CategoriaOcorrencia.VIA_PUBLICA, carlos, agora.minusDays(3));
        buraco.setStatus(StatusOcorrencia.EM_ANALISE);
        buraco.setAtualizadaEm(agora.minusDays(2));
        buraco.setAtualizadaPor(admin);
        buraco.setRespostaAdmin("Solicitação enviada à prefeitura.");
        ocorrenciaRepository.save(buraco);
        ocorrenciaRepository.save(new Ocorrencia("Poste apagado", "O poste da esquina está apagado há uma semana.",
                "Rua das Flores com Rua das Palmeiras", CategoriaOcorrencia.ILUMINACAO, carlos, agora.minusHours(5)));

        LocalDate amanha = agora.toLocalDate().plusDays(1);
        espacoRepository.findAllByOrderByNomeAsc().stream().findFirst().ifPresent(espaco ->
                reservaRepository.save(new Reserva(espaco, carlos, amanha.atTime(LocalTime.of(18, 0)),
                        amanha.atTime(LocalTime.of(22, 0)), agora)));

        Enquete enquete = new Enquete("Qual o melhor dia para a festa junina do bairro?",
                "A festa será na praça central. Vote até o fim da semana.", agora.plusDays(7), moderador, agora);
        enquete.adicionarOpcao("Sábado");
        enquete.adicionarOpcao("Domingo");
        enquete.adicionarOpcao("Feriado de Corpus Christi");
        enqueteRepository.save(enquete);

        log.info("Dados de demonstração criados (moderador, moradores, avisos, ocorrências, reserva e enquete)");
    }

    private Usuario usuario(String nome, String email, String senha, Perfil perfil, StatusConta status,
                            String endereco, LocalDateTime agora) {
        Usuario u = new Usuario(nome, email, passwordEncoder.encode(senha), perfil, status, agora);
        u.setEndereco(endereco);
        return usuarioRepository.save(u);
    }
}
