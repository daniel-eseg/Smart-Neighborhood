package br.com.smartneighborhood.usuarios.dto;

import br.com.smartneighborhood.usuarios.model.TipoUsuario;
import br.com.smartneighborhood.usuarios.model.Usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        String cpf,
        String endereco,
        TipoUsuario tipo,
        boolean ativo,
        LocalDateTime criadoEm
) {
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getCpf(),
                u.getEndereco(), u.getTipo(), u.isAtivo(), u.getCriadoEm());
    }
}
