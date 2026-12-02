package br.com.smartneighborhood.web.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Log das ações importantes (RS-04), consultado pelo administrador. */
@Entity
@Table(name = "registro_atividade")
@Getter
@NoArgsConstructor
public class RegistroAtividade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime quando;

    /** E-mail de quem fez a ação (texto, para o log continuar legível mesmo se o usuário mudar). */
    @Column(nullable = false, length = 120)
    private String usuario;

    @Column(nullable = false, length = 255)
    private String acao;

    public RegistroAtividade(LocalDateTime quando, String usuario, String acao) {
        this.quando = quando;
        this.usuario = usuario;
        this.acao = acao.length() > 255 ? acao.substring(0, 255) : acao;
    }
}
