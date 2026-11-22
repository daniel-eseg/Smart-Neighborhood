package br.com.smartneighborhood.reservas.client;

import br.com.smartneighborhood.reservas.exception.ServicoIndisponivelException;
import br.com.smartneighborhood.reservas.exception.UsuarioNaoEncontradoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Testa a traducao das respostas do usuarios-service sem inicia-lo:
 * o MockRestServiceServer simula as respostas HTTP.
 */
@DisplayName("UsuarioRestClient - comunicacao com o usuarios-service (respostas simuladas)")
class UsuarioRestClientTest {

    private static final String BASE = "http://usuarios-service";

    private MockRestServiceServer servidor;
    private UsuarioRestClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        servidor = MockRestServiceServer.bindTo(builder).build();
        client = new UsuarioRestClient(builder.build());
    }

    @Test
    @DisplayName("Quando o usuario existe deve converter o JSON recebido")
    void buscarUsuario_quandoExiste_deveRetornarDados() {
        servidor.expect(requestTo(BASE + "/usuarios/2"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":2,"nome":"Carlos Shine","email":"carlos@email.com",
                         "tipo":"MORADOR","ativo":true}""", MediaType.APPLICATION_JSON));

        UsuarioResumo usuario = client.buscarUsuario(2L);

        assertThat(usuario.nome()).isEqualTo("Carlos Shine");
        assertThat(usuario.isMorador()).isTrue();
        assertThat(usuario.ativo()).isTrue();
        servidor.verify();
    }

    @Test
    @DisplayName("Quando o usuarios-service responde 404 deve lancar UsuarioNaoEncontradoException")
    void buscarUsuario_quandoRetorna404_deveLancarUsuarioNaoEncontrado() {
        servidor.expect(requestTo(BASE + "/usuarios/99")).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.buscarUsuario(99L))
                .isInstanceOf(UsuarioNaoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Quando o usuarios-service responde 500 deve lancar ServicoIndisponivelException")
    void buscarUsuario_quandoServicoFalha_deveLancarServicoIndisponivel() {
        servidor.expect(requestTo(BASE + "/usuarios/2")).andRespond(withServerError());

        assertThatThrownBy(() -> client.buscarUsuario(2L))
                .isInstanceOf(ServicoIndisponivelException.class)
                .hasMessageContaining("500");
    }
}
