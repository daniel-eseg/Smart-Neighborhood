package br.com.smartneighborhood.web.dto;

import br.com.smartneighborhood.web.model.CategoriaOcorrencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OcorrenciaForm {

    @NotBlank(message = "Informe um título curto")
    @Size(max = 100, message = "O título pode ter no máximo 100 caracteres")
    private String titulo;

    @NotNull(message = "Escolha a categoria")
    private CategoriaOcorrencia categoria;

    @NotBlank(message = "Descreva o problema")
    @Size(min = 5, max = 1000, message = "A descrição deve ter entre 5 e 1000 caracteres")
    private String descricao;

    @NotBlank(message = "Informe o local (endereço ou ponto de referência)")
    @Size(max = 150, message = "O local pode ter no máximo 150 caracteres")
    private String localizacao;
}
