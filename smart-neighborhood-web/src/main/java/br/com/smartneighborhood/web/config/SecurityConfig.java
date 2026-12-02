package br.com.smartneighborhood.web.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Autenticação (RS-02) e permissões por perfil (RS-03), verificadas no servidor a cada requisição.
 * Esconder botões no Thymeleaf (sec:authorize) é só conforto visual: quem digitar a URL de uma
 * operação proibida recebe HTTP 403. As regras valem de cima para baixo (a primeira que casar).
 *
 * Regras "por registro" (morador só vê a própria ocorrência, só o dono cancela a reserva...)
 * ficam nos services, que lançam AcessoNegadoException.
 */
@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // públicos: arquivos estáticos, login, cadastro de morador, health check do Render
                .requestMatchers("/css/**", "/js/**", "/img/**", "/favicon.ico").permitAll()
                .requestMatchers("/login", "/cadastro", "/error").permitAll()
                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()

                // administração do bairro: só ADMIN
                .requestMatchers("/usuarios/**", "/atividades/**", "/h2-console/**").hasRole("ADMIN")
                .requestMatchers("/ocorrencias/*/status").hasRole("ADMIN")

                // comunicação oficial e enquetes: ADMIN e MODERADOR
                .requestMatchers("/avisos/novo", "/avisos/salvar", "/avisos/*/excluir").hasAnyRole("ADMIN", "MODERADOR")
                .requestMatchers("/enquetes/nova", "/enquetes/salvar", "/enquetes/*/encerrar").hasAnyRole("ADMIN", "MODERADOR")

                // registrar ocorrência e reservar espaço: só MORADOR
                .requestMatchers("/ocorrencias/nova", "/ocorrencias/salvar").hasRole("MORADOR")
                .requestMatchers("/reservas/nova", "/reservas/salvar").hasRole("MORADOR")

                // o resto (painel, listagens, votar, cancelar a própria reserva) exige estar logado
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .defaultSuccessUrl("/", true)
                // conta PENDENTE ou DESATIVADA tem mensagem própria na tela de login
                .failureHandler((request, response, exception) -> response.sendRedirect(
                        request.getContextPath() + (exception instanceof DisabledException ? "/login?inativa" : "/login?error")))
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/login?sair")
                .permitAll())
            .exceptionHandling(ex -> ex.accessDeniedPage("/acesso-negado"))
            // CSRF continua ligado; o console do H2 não envia o token
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
            // o console do H2 usa frames da mesma origem
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }

    /** Senhas guardadas com hash BCrypt. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
