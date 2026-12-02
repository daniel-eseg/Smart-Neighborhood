package br.com.smartneighborhood.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Data
public class EnqueteForm {

    @NotBlank(message = "Escreva a pergunta")
    @Size(max = 200, message = "A pergunta pode ter no máximo 200 caracteres")
    private String pergunta;

    @Size(max = 500, message = "A descrição pode ter no máximo 500 caracteres")
    private String descricao;

    @NotNull(message = "Informe quando a votação termina")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") // formato do <input type="datetime-local">
    private LocalDateTime encerraEm;

    /** Uma opção por linha. */
    @NotBlank(message = "Escreva as opções, uma por linha")
    private String opcoes;

    /** Opções sem linhas em branco e sem espaços nas pontas. */
    public List<String> listaOpcoes() {
        if (opcoes == null) {
            return List.of();
        }
        return Arrays.stream(opcoes.split("\\R"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
