package br.com.smartneighborhood.web.dto;

import br.com.smartneighborhood.web.model.StatusOcorrencia;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class StatusOcorrenciaForm {

    @NotNull(message = "Escolha o novo status")
    private StatusOcorrencia status;

    @Size(max = 500, message = "A resposta pode ter no máximo 500 caracteres")
    private String resposta;
}
