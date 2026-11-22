package br.com.smartneighborhood.ocorrencias.repository;

import br.com.smartneighborhood.ocorrencias.model.Ocorrencia;
import br.com.smartneighborhood.ocorrencias.model.StatusOcorrencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {

    List<Ocorrencia> findAllByOrderByCriadaEmDesc();

    List<Ocorrencia> findByMoradorIdOrderByCriadaEmDesc(Long moradorId);

    List<Ocorrencia> findByStatusOrderByCriadaEmDesc(StatusOcorrencia status);
}
