package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.dto.AvisoForm;
import br.com.smartneighborhood.web.model.Aviso;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.repository.AvisoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Avisos da administração (RU-01) e histórico (RU-07). */
@Service
public class AvisoService {

    private final AvisoRepository repository;
    private final AtividadeService atividadeService;
    private final Clock clock;

    public AvisoService(AvisoRepository repository, AtividadeService atividadeService, Clock clock) {
        this.repository = repository;
        this.atividadeService = atividadeService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Aviso> listar() {
        return repository.findAllByOrderByImportanteDescPublicadoEmDesc();
    }

    @Transactional(readOnly = true)
    public List<Aviso> recentes() {
        return repository.findTop3ByOrderByPublicadoEmDesc();
    }

    @Transactional
    public Aviso publicar(AvisoForm form, Usuario autor) {
        if (!autor.isGestor()) {
            throw new AcessoNegadoException("Apenas administradores e moderadores publicam avisos");
        }
        Aviso aviso = new Aviso(form.getTitulo().trim(), form.getConteudo().trim(), form.isImportante(),
                autor, LocalDateTime.now(clock));
        Aviso salvo = repository.save(aviso);
        atividadeService.registrar(autor.getEmail(), "Publicou o aviso \"" + salvo.getTitulo() + "\"");
        return salvo;
    }

    @Transactional
    public void excluir(Long id, Usuario usuario) {
        if (!usuario.isGestor()) {
            throw new AcessoNegadoException("Apenas administradores e moderadores excluem avisos");
        }
        Aviso aviso = repository.findById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("Aviso " + id + " não encontrado"));
        repository.delete(aviso);
        atividadeService.registrar(usuario.getEmail(), "Excluiu o aviso \"" + aviso.getTitulo() + "\"");
    }
}
