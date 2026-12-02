package br.com.smartneighborhood.web.dto;

/** Linha do resultado de uma enquete: opção, quantidade de votos e percentual (0 a 100). */
public record ResultadoOpcao(Long opcaoId, String texto, long votos, int percentual) {
}
