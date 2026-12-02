package br.com.smartneighborhood.web.repository;

import br.com.smartneighborhood.web.model.Espaco;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EspacoRepository extends JpaRepository<Espaco, Long> {

    List<Espaco> findAllByOrderByNomeAsc();
}
