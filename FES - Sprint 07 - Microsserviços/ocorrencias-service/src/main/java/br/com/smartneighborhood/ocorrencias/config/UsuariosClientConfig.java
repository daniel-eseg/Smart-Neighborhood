package br.com.smartneighborhood.ocorrencias.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class UsuariosClientConfig {

    /** RestClient apontando para o usuarios-service, com timeout para nao travar em caso de falha. */
    @Bean
    public RestClient usuariosRestClient(RestClient.Builder builder,
                                         @Value("${servicos.usuarios.url}") String url,
                                         @Value("${servicos.usuarios.timeout-ms:3000}") int timeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutMs);
        factory.setReadTimeout(timeoutMs);
        return builder.baseUrl(url).requestFactory(factory).build();
    }
}
