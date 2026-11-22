package br.com.smartneighborhood.ocorrencias.client;

import br.com.smartneighborhood.ocorrencias.exception.ServicoIndisponivelException;
import br.com.smartneighborhood.ocorrencias.exception.UsuarioNaoEncontradoException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * Comunicacao REST sincrona com o usuarios-service: GET {usuarios.url}/usuarios/{id}.
 * Traduz as falhas de comunicacao em excecoes de negocio deste servico.
 */
@Component
public class UsuarioRestClient implements UsuarioClient {

    private final RestClient restClient;

    public UsuarioRestClient(RestClient usuariosRestClient) {
        this.restClient = usuariosRestClient;
    }

    @Override
    public UsuarioResumo buscarUsuario(Long id) {
        try {
            UsuarioResumo usuario = restClient.get()
                    .uri("/usuarios/{id}", id)
                    .retrieve()
                    .body(UsuarioResumo.class);
            if (usuario == null) {
                throw new ServicoIndisponivelException("usuarios-service retornou resposta vazia");
            }
            return usuario;
        } catch (HttpClientErrorException.NotFound e) {
            throw new UsuarioNaoEncontradoException(id);
        } catch (RestClientResponseException e) {
            throw new ServicoIndisponivelException(
                    "usuarios-service respondeu com erro HTTP " + e.getStatusCode().value());
        } catch (ResourceAccessException e) {
            throw new ServicoIndisponivelException(
                    "Nao foi possivel conectar ao usuarios-service. Verifique se ele esta em execucao.");
        }
    }
}
