package br.com.smartneighborhood.web.repository;

import br.com.smartneighborhood.web.model.Enquete;
import br.com.smartneighborhood.web.model.OpcaoEnquete;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.model.Voto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VotoRepository extends JpaRepository<Voto, Long> {

    boolean existsByEnqueteAndUsuario(Enquete enquete, Usuario usuario);

    Optional<Voto> findByEnqueteAndUsuario(Enquete enquete, Usuario usuario);

    long countByEnquete(Enquete enquete);

    long countByOpcao(OpcaoEnquete opcao);
}
