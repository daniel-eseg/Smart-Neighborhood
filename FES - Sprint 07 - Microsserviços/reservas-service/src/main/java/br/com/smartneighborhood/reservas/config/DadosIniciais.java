package br.com.smartneighborhood.reservas.config;

import br.com.smartneighborhood.reservas.model.Espaco;
import br.com.smartneighborhood.reservas.repository.EspacoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Cadastra os espacos comuns (os mesmos da Sprint 05) na primeira execucao. */
@Component
public class DadosIniciais implements CommandLineRunner {

    private final EspacoRepository repository;

    public DadosIniciais(EspacoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(new Espaco("Salao de Festas", 80));     // id 1
        repository.save(new Espaco("Quadra Esportiva", 30));    // id 2
        repository.save(new Espaco("Churrasqueira", 25));       // id 3
        repository.save(new Espaco("Sala de Reunioes", 15));    // id 4
    }
}
