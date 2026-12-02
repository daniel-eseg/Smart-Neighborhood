package br.com.smartneighborhood.web.web;

import br.com.smartneighborhood.web.config.DadosIniciais;
import br.com.smartneighborhood.web.model.Enquete;
import br.com.smartneighborhood.web.model.Ocorrencia;
import br.com.smartneighborhood.web.model.StatusOcorrencia;
import br.com.smartneighborhood.web.repository.EnqueteRepository;
import br.com.smartneighborhood.web.repository.EspacoRepository;
import br.com.smartneighborhood.web.repository.OcorrenciaRepository;
import br.com.smartneighborhood.web.repository.ReservaRepository;
import br.com.smartneighborhood.web.repository.VotoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Integração completa (controller + service + JPA + H2 + Thymeleaf): todas as páginas renderizam para cada
 * perfil e os fluxos principais gravam no banco. @Transactional desfaz as alterações ao fim de cada teste.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class FluxoWebTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private OcorrenciaRepository ocorrenciaRepository;

    @Autowired
    private EspacoRepository espacoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private EnqueteRepository enqueteRepository;

    @Autowired
    private VotoRepository votoRepository;

    private Ocorrencia primeiraOcorrencia() {
        return ocorrenciaRepository.findAllByOrderByCriadaEmDesc().getFirst();
    }

    private Enquete primeiraEnquete() {
        return enqueteRepository.findAllByOrderByCriadaEmDesc().getFirst();
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_ADMIN)
    @DisplayName("Todas as páginas do administrador renderizam (HTTP 200)")
    void paginasDoAdmin() throws Exception {
        long ocorrencia = primeiraOcorrencia().getId();
        long enquete = primeiraEnquete().getId();
        for (String url : new String[]{"/", "/avisos", "/avisos/novo", "/ocorrencias", "/ocorrencias?status=ABERTA",
                "/ocorrencias/" + ocorrencia, "/reservas", "/enquetes", "/enquetes/nova", "/enquetes/" + enquete,
                "/usuarios", "/usuarios/novo", "/atividades"}) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_CARLOS)
    @DisplayName("Todas as páginas do morador renderizam (HTTP 200)")
    void paginasDoMorador() throws Exception {
        long ocorrencia = primeiraOcorrencia().getId();
        for (String url : new String[]{"/", "/avisos", "/ocorrencias", "/ocorrencias/nova", "/ocorrencias/" + ocorrencia,
                "/reservas", "/reservas/nova", "/enquetes", "/enquetes/" + primeiraEnquete().getId()}) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_ALEX)
    @DisplayName("Morador não abre a ocorrência de outro morador (403)")
    void moradorNaoVeOcorrenciaDeOutro() throws Exception {
        mvc.perform(get("/ocorrencias/" + primeiraOcorrencia().getId())).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_ALEX)
    @DisplayName("Morador registra ocorrência e é levado ao acompanhamento dela")
    void moradorRegistraOcorrencia() throws Exception {
        long antes = ocorrenciaRepository.count();

        mvc.perform(post("/ocorrencias/salvar").with(csrf())
                        .param("titulo", "Lixo acumulado")
                        .param("categoria", "LIMPEZA")
                        .param("localizacao", "Praça central")
                        .param("descricao", "Lixo acumulado há três dias"))
                .andExpect(status().is3xxRedirection());

        assertThat(ocorrenciaRepository.count()).isEqualTo(antes + 1);
        assertThat(primeiraOcorrencia().getStatus()).isEqualTo(StatusOcorrencia.ABERTA);
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_ALEX)
    @DisplayName("Formulário inválido volta com mensagens de erro e não grava")
    void ocorrenciaInvalida_voltaAoFormulario() throws Exception {
        long antes = ocorrenciaRepository.count();

        mvc.perform(post("/ocorrencias/salvar").with(csrf()).param("titulo", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("ocorrencias/form"))
                .andExpect(content().string(containsString("Informe um título curto")));

        assertThat(ocorrenciaRepository.count()).isEqualTo(antes);
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_ADMIN)
    @DisplayName("Administrador avança o status da ocorrência")
    void adminAvancaStatus() throws Exception {
        Ocorrencia o = ocorrenciaRepository.findByStatusOrderByCriadaEmDesc(StatusOcorrencia.ABERTA).getFirst();

        mvc.perform(post("/ocorrencias/" + o.getId() + "/status").with(csrf())
                        .param("status", "EM_EXECUCAO").param("resposta", "Equipe a caminho"))
                .andExpect(status().is3xxRedirection());

        assertThat(ocorrenciaRepository.findById(o.getId()).orElseThrow().getStatus()).isEqualTo(StatusOcorrencia.EM_EXECUCAO);
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_ALEX)
    @DisplayName("Reserva em horário livre é gravada; a mesma faixa depois é bloqueada por conflito")
    void reservaEConflito() throws Exception {
        long espaco = espacoRepository.findAllByOrderByNomeAsc().getLast().getId();
        String dia = LocalDate.now().plusDays(10).toString();
        long antes = reservaRepository.count();

        mvc.perform(post("/reservas/salvar").with(csrf())
                        .param("espacoId", String.valueOf(espaco))
                        .param("inicio", dia + "T14:00").param("fim", dia + "T18:00"))
                .andExpect(status().is3xxRedirection());
        assertThat(reservaRepository.count()).isEqualTo(antes + 1);

        mvc.perform(post("/reservas/salvar").with(csrf())
                        .param("espacoId", String.valueOf(espaco))
                        .param("inicio", dia + "T16:00").param("fim", dia + "T20:00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("já tem reserva confirmada")));
        assertThat(reservaRepository.count()).isEqualTo(antes + 1);
    }

    @Test
    @WithUserDetails(DadosIniciais.EMAIL_CARLOS)
    @DisplayName("Morador vota uma vez; o segundo voto é recusado")
    void votoUnico() throws Exception {
        Enquete enquete = primeiraEnquete();
        long opcao = enquete.getOpcoes().getFirst().getId();

        mvc.perform(post("/enquetes/" + enquete.getId() + "/votar").with(csrf()).param("opcaoId", String.valueOf(opcao)))
                .andExpect(status().is3xxRedirection());
        mvc.perform(post("/enquetes/" + enquete.getId() + "/votar").with(csrf()).param("opcaoId", String.valueOf(opcao)))
                .andExpect(status().is3xxRedirection());

        assertThat(votoRepository.countByEnquete(enquete)).isEqualTo(1);
    }
}
