package br.com.smartneighborhood.web.repository;

import br.com.smartneighborhood.web.model.Perfil;
import br.com.smartneighborhood.web.model.StatusConta;
import br.com.smartneighborhood.web.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    long countByPerfilAndStatus(Perfil perfil, StatusConta status);

    long countByStatus(StatusConta status);

    List<Usuario> findAllByOrderByNomeAsc();

    List<Usuario> findByStatusOrderByCriadoEmAsc(StatusConta status);
}
