package br.com.smartneighborhood.reservas.repository;

import br.com.smartneighborhood.reservas.model.Espaco;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EspacoRepository extends JpaRepository<Espaco, Long> {

    List<Espaco> findByAtivoTrueOrderByNomeAsc();
}
