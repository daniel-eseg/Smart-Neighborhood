package br.com.smartneighborhood.usuarios.repository;

import br.com.smartneighborhood.usuarios.model.TipoUsuario;
import br.com.smartneighborhood.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    long countByTipoAndAtivoTrue(TipoUsuario tipo);

    List<Usuario> findByTipoOrderByNomeAsc(TipoUsuario tipo);

    List<Usuario> findAllByOrderByNomeAsc();
}
