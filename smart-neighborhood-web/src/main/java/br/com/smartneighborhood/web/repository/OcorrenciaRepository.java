package br.com.smartneighborhood.web.repository;

import br.com.smartneighborhood.web.model.Ocorrencia;
import br.com.smartneighborhood.web.model.StatusOcorrencia;
import br.com.smartneighborhood.web.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {

    List<Ocorrencia> findAllByOrderByCriadaEmDesc();

    List<Ocorrencia> findByStatusOrderByCriadaEmDesc(StatusOcorrencia status);

    List<Ocorrencia> findByAutorOrderByCriadaEmDesc(Usuario autor);

    List<Ocorrencia> findByAutorAndStatusOrderByCriadaEmDesc(Usuario autor, StatusOcorrencia status);

    long countByStatus(StatusOcorrencia status);

    long countByAutorAndStatusNot(Usuario autor, StatusOcorrencia status);
}
