package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.dto.EnqueteForm;
import br.com.smartneighborhood.web.dto.ResultadoOpcao;
import br.com.smartneighborhood.web.model.Enquete;
import br.com.smartneighborhood.web.model.OpcaoEnquete;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.model.Voto;
import br.com.smartneighborhood.web.repository.EnqueteRepository;
import br.com.smartneighborhood.web.repository.VotoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Enquetes da comunidade (RU-05): um voto por usuário, só enquanto a votação estiver aberta. */
@Service
public class EnqueteService {

    static final int MIN_OPCOES = 2;
    static final int MAX_OPCOES = 10;

    private final EnqueteRepository enqueteRepository;
    private final VotoRepository votoRepository;
    private final AtividadeService atividadeService;
    private final Clock clock;

    public EnqueteService(EnqueteRepository enqueteRepository, VotoRepository votoRepository,
                          AtividadeService atividadeService, Clock clock) {
        this.enqueteRepository = enqueteRepository;
        this.votoRepository = votoRepository;
        this.atividadeService = atividadeService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Enquete> listar() {
        return enqueteRepository.findAllByOrderByCriadaEmDesc();
    }

    @Transactional(readOnly = true)
    public Enquete buscar(Long id) {
        return enqueteRepository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Enquete " + id + " não encontrada"));
    }

    public boolean estaAberta(Enquete enquete) {
        return enquete.isAberta(agora());
    }

    @Transactional
    public Enquete criar(EnqueteForm form, Usuario autor) {
        if (!autor.isGestor()) {
            throw new AcessoNegadoException("Apenas administradores e moderadores criam enquetes");
        }
        List<String> opcoes = form.listaOpcoes();
        if (opcoes.size() < MIN_OPCOES || opcoes.size() > MAX_OPCOES) {
            throw new RegraNegocioException("opcoes", "Informe de " + MIN_OPCOES + " a " + MAX_OPCOES + " opções, uma por linha");
        }
        var semRepeticao = new HashSet<String>();
        for (String opcao : opcoes) {
            if (opcao.length() > 120) {
                throw new RegraNegocioException("opcoes", "Cada opção pode ter no máximo 120 caracteres");
            }
            if (!semRepeticao.add(opcao.toLowerCase(Locale.ROOT))) {
                throw new RegraNegocioException("opcoes", "A opção \"" + opcao + "\" está repetida");
            }
        }
        LocalDateTime agora = agora();
        if (!form.getEncerraEm().isAfter(agora)) {
            throw new RegraNegocioException("encerraEm", "O encerramento deve ser no futuro");
        }

        String descricao = form.getDescricao() == null || form.getDescricao().isBlank() ? null : form.getDescricao().trim();
        Enquete enquete = new Enquete(form.getPergunta().trim(), descricao, form.getEncerraEm(), autor, agora);
        opcoes.forEach(enquete::adicionarOpcao);
        Enquete salva = enqueteRepository.save(enquete);
        atividadeService.registrar(autor.getEmail(), "Criou a enquete \"" + salva.getPergunta() + "\"");
        return salva;
    }

    @Transactional
    public Voto votar(Long enqueteId, Long opcaoId, Usuario usuario) {
        Enquete enquete = buscar(enqueteId);
        if (!usuario.isAtivo()) {
            throw new RegraNegocioException("Sua conta não está ativa");
        }
        if (!enquete.isAberta(agora())) {
            throw new RegraNegocioException("Esta enquete está encerrada");
        }
        if (votoRepository.existsByEnqueteAndUsuario(enquete, usuario)) {
            throw new RegraNegocioException("Você já votou nesta enquete");
        }
        OpcaoEnquete opcao = enquete.getOpcoes().stream()
                .filter(o -> o.getId().equals(opcaoId))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Escolha uma das opções da enquete"));
        Voto voto = votoRepository.save(new Voto(enquete, opcao, usuario, agora()));
        atividadeService.registrar(usuario.getEmail(), "Votou na enquete #" + enqueteId);
        return voto;
    }

    @Transactional
    public Enquete encerrar(Long id, Usuario usuario) {
        if (!usuario.isGestor()) {
            throw new AcessoNegadoException("Apenas administradores e moderadores encerram enquetes");
        }
        Enquete enquete = buscar(id);
        if (!enquete.isAberta(agora())) {
            throw new RegraNegocioException("Esta enquete já está encerrada");
        }
        enquete.setEncerradaManualmente(true);
        Enquete salva = enqueteRepository.save(enquete);
        atividadeService.registrar(usuario.getEmail(), "Encerrou a enquete #" + id);
        return salva;
    }

    @Transactional(readOnly = true)
    public List<ResultadoOpcao> resultado(Enquete enquete) {
        long total = votoRepository.countByEnquete(enquete);
        return enquete.getOpcoes().stream()
                .map(o -> {
                    long votos = votoRepository.countByOpcao(o);
                    int percentual = total == 0 ? 0 : (int) Math.round(votos * 100.0 / total);
                    return new ResultadoOpcao(o.getId(), o.getTexto(), votos, percentual);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public long totalVotos(Enquete enquete) {
        return votoRepository.countByEnquete(enquete);
    }

    @Transactional(readOnly = true)
    public Optional<Voto> votoDe(Enquete enquete, Usuario usuario) {
        return votoRepository.findByEnqueteAndUsuario(enquete, usuario);
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(clock);
    }
}
