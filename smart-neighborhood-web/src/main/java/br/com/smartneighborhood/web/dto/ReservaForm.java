package br.com.smartneighborhood.web.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Data
public class ReservaForm {

    @NotNull(message = "Escolha o espaço")
    private Long espacoId;

    @NotNull(message = "Informe o início")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") // formato do <input type="datetime-local">
    private LocalDateTime inicio;

    @NotNull(message = "Informe o término")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") // formato do <input type="datetime-local">
    private LocalDateTime fim;
}
