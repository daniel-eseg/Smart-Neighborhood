package br.com.smartneighborhood.usuarios.dto;

import br.com.smartneighborhood.usuarios.model.TipoUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "nome e obrigatorio")
        @Size(max = 100, message = "nome deve ter no maximo 100 caracteres")
        String nome,

        @NotBlank(message = "email e obrigatorio")
        @Email(message = "email invalido")
        String email,

        @Pattern(regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}", message = "cpf deve estar no formato 000.000.000-00")
        String cpf,

        @Size(max = 150, message = "endereco deve ter no maximo 150 caracteres")
        String endereco,

        @NotNull(message = "tipo e obrigatorio (MORADOR, ADMIN ou MODERADOR)")
        TipoUsuario tipo
) {
}
