package br.com.smartneighborhood.web.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Relógio usado pelas regras de data ("reserva no passado", "enquete encerrada").
 * O servidor do Render roda em UTC; fixar o fuso de São Paulo evita que uma reserva às 20h seja
 * tratada como 23h. Nos testes unitários os services recebem um Clock.fixed, o que torna as datas repetíveis.
 */
@Configuration
public class RelogioConfig {

    @Bean
    Clock clock(@Value("${smartneighborhood.fuso:America/Sao_Paulo}") String fuso) {
        return Clock.system(ZoneId.of(fuso));
    }
}
