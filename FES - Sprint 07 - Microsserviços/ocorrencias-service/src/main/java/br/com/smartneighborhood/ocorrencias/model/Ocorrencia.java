package br.com.smartneighborhood.ocorrencias.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "ocorrencias")
public class Ocorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String descricao;

    /** Caminho/URL da foto anexada (RS-06). */
    @Column(length = 255)
    private String foto;

    /** Localizacao textual do problema (RS-06). */
    @Column(length = 255)
    private String localizacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusOcorrencia status;

    /** Referencia ao usuario (dono do dado: usuarios-service). Nao ha FK entre bancos. */
    @Column(nullable = false)
    private Long moradorId;

    private Long atualizadoPorAdminId;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    private LocalDateTime atualizadaEm;

    protected Ocorrencia() {
        // exigido pelo JPA
    }

    public Ocorrencia(String descricao, String foto, String localizacao, Long moradorId, LocalDateTime criadaEm) {
        this.descricao = descricao;
        this.foto = foto;
        this.localizacao = localizacao;
        this.moradorId = moradorId;
        this.criadaEm = criadaEm;
        this.status = StatusOcorrencia.ABERTA;
    }

    public void alterarStatus(StatusOcorrencia novo, Long adminId, LocalDateTime quando) {
        this.status = novo;
        this.atualizadoPorAdminId = adminId;
        this.atualizadaEm = quando;
    }

    public boolean pertenceA(Long usuarioId) {
        return moradorId.equals(usuarioId);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDescricao() { return descricao; }
    public String getFoto() { return foto; }
    public String getLocalizacao() { return localizacao; }
    public StatusOcorrencia getStatus() { return status; }
    public Long getMoradorId() { return moradorId; }
    public Long getAtualizadoPorAdminId() { return atualizadoPorAdminId; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public LocalDateTime getAtualizadaEm() { return atualizadaEm; }
}
