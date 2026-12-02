package br.com.smartneighborhood.web.dto;

import br.com.smartneighborhood.web.model.Perfil;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Dados do formulário de usuário: usado no cadastro público (perfil sempre MORADOR)
 * e no cadastro feito pelo administrador (que escolhe o perfil).
 */
@Data
public class UsuarioForm {

    @NotBlank(message = "Informe o nome")
    @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres")
    private String nome;

    @NotBlank(message = "Informe o e-mail")
    @Email(message = "E-mail inválido")
    @Size(max = 120, message = "O e-mail pode ter no máximo 120 caracteres")
    private String email;

    @Pattern(regexp = "^$|^[0-9()+\\-\\s]{8,20}$", message = "Telefone inválido (use só números, espaços, parênteses e hífen)")
    private String telefone;

    @Size(max = 150, message = "O endereço pode ter no máximo 150 caracteres")
    private String endereco;

    /** Ignorado no cadastro público. */
    private Perfil perfil = Perfil.MORADOR;

    @NotBlank(message = "Informe a senha")
    @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres")
    private String senha;
}
