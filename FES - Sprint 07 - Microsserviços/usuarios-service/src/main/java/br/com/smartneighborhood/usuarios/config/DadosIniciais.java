package br.com.smartneighborhood.usuarios.config;

import br.com.smartneighborhood.usuarios.model.TipoUsuario;
import br.com.smartneighborhood.usuarios.model.Usuario;
import br.com.smartneighborhood.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

/** Cadastra os usuarios de exemplo (os mesmos da Sprint 05/06) na primeira execucao. */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final UsuarioRepository repository;
    private final Clock clock;

    public DadosIniciais(UsuarioRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        LocalDateTime agora = LocalDateTime.now(clock);
        repository.save(new Usuario("Administrador do Bairro", "admin@bairro.com", "000.000.000-00",
                null, TipoUsuario.ADMIN, agora));                                   // id 1
        repository.save(new Usuario("Carlos Shine", "carlos@email.com", "111.111.111-11",
                "Rua das Flores, 10", TipoUsuario.MORADOR, agora));                  // id 2
        repository.save(new Usuario("Alex Aquele", "alex@email.com", "222.222.222-22",
                "Av. Principal, 45", TipoUsuario.MORADOR, agora));                   // id 3
    }
}
