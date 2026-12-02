package br.com.smartneighborhood.web.service;

import br.com.smartneighborhood.web.model.Perfil;
import br.com.smartneighborhood.web.model.StatusConta;
import br.com.smartneighborhood.web.model.Usuario;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Objetos comuns aos testes unitários. O relógio é fixo: "agora" = 01/12/2026 12:00 em São Paulo. */
final class Fixtures {

    static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    static final Clock RELOGIO = Clock.fixed(Instant.parse("2026-12-01T15:00:00Z"), FUSO);
    static final LocalDateTime AGORA = LocalDateTime.now(RELOGIO);

    private Fixtures() {
    }

    static Usuario usuario(long id, Perfil perfil) {
        Usuario u = new Usuario("Usuário " + id, "usuario" + id + "@email.com", "hash", perfil, StatusConta.ATIVA, AGORA);
        u.setId(id);
        u.setEndereco("Rua " + id);
        return u;
    }

    static Usuario morador(long id) {
        return usuario(id, Perfil.MORADOR);
    }

    static Usuario admin(long id) {
        return usuario(id, Perfil.ADMIN);
    }

    static Usuario moderador(long id) {
        return usuario(id, Perfil.MODERADOR);
    }
}
