package br.com.smartneighborhood.web.repository;

import br.com.smartneighborhood.web.model.Aviso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AvisoRepository extends JpaRepository<Aviso, Long> {

    /** Importantes primeiro, depois do mais recente para o mais antigo (histórico, RU-07). */
    List<Aviso> findAllByOrderByImportanteDescPublicadoEmDesc();

    List<Aviso> findTop3ByOrderByPublicadoEmDesc();
}
