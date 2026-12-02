package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.model.RegistroAtividade;
import br.com.smartneighborhood.web.repository.RegistroAtividadeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/** Log de ações (RS-04): quem fez o quê e quando. */
@Service
public class AtividadeService {

    private final RegistroAtividadeRepository repository;
    private final Clock clock;

    public AtividadeService(RegistroAtividadeRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public void registrar(String usuario, String acao) {
        repository.save(new RegistroAtividade(LocalDateTime.now(clock), usuario, acao));
    }

    @Transactional(readOnly = true)
    public List<RegistroAtividade> recentes() {
        return repository.findTop200ByOrderByQuandoDesc();
    }
}
