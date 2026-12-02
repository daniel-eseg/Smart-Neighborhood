package br.com.smartneighborhood.web.repository;

import br.com.smartneighborhood.web.model.Enquete;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnqueteRepository extends JpaRepository<Enquete, Long> {

    List<Enquete> findAllByOrderByCriadaEmDesc();
}
