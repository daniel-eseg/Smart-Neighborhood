package br.com.smartneighborhood.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AvisoForm {

    @NotBlank(message = "Informe o título")
    @Size(max = 120, message = "O título pode ter no máximo 120 caracteres")
    private String titulo;

    @NotBlank(message = "Escreva o conteúdo do aviso")
    @Size(max = 2000, message = "O aviso pode ter no máximo 2000 caracteres")
    private String conteudo;

    private boolean importante;
}
