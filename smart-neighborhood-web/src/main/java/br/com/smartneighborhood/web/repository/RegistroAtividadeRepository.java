package br.com.smartneighborhood.web.repository;

import br.com.smartneighborhood.web.model.RegistroAtividade;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistroAtividadeRepository extends JpaRepository<RegistroAtividade, Long> {

    List<RegistroAtividade> findTop200ByOrderByQuandoDesc();
}
