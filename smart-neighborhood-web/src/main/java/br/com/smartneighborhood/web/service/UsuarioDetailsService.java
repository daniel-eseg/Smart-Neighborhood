package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.model.StatusConta;
import br.com.smartneighborhood.web.model.Usuario;
import br.com.smartneighborhood.web.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Ponte entre a tabela usuario e o Spring Security (RS-02).
 * No login o Spring chama loadUserByUsername (o "username" é o e-mail), compara a senha com o hash BCrypt
 * e guarda o perfil como role. Contas PENDENTES ou DESATIVADAS voltam como "disabled" e não entram.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository repository;

    public UsuarioDetailsService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = repository.findByEmail(UsuarioService.normalizarEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));
        return User.withUsername(usuario.getEmail())
                .password(usuario.getSenha())
                .roles(usuario.getPerfil().name())
                .disabled(usuario.getStatus() != StatusConta.ATIVA)
                .build();
    }
}
