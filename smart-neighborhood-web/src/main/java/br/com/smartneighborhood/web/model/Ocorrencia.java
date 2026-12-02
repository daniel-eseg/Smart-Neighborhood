package br.com.smartneighborhood.web.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Problema relatado por um morador (RU-02) e acompanhado até a solução (RU-03). */
@Entity
@Table(name = "ocorrencia")
@Getter
@Setter
@NoArgsConstructor
public class Ocorrencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false, length = 1000)
    private String descricao;

    /** Endereço ou ponto de referência (RS-06). */
    @Column(nullable = false, length = 150)
    private String localizacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategoriaOcorrencia categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusOcorrencia status;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id")
    private Usuario autor;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    private LocalDateTime atualizadaEm;

    @ManyToOne
    @JoinColumn(name = "atualizada_por_id")
    private Usuario atualizadaPor;

    /** Comentário do administrador ao mudar o status (ex.: "equipe agendada para sexta"). */
    @Column(length = 500)
    private String respostaAdmin;

    public Ocorrencia(String titulo, String descricao, String localizacao, CategoriaOcorrencia categoria,
                      Usuario autor, LocalDateTime criadaEm) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.localizacao = localizacao;
        this.categoria = categoria;
        this.autor = autor;
        this.criadaEm = criadaEm;
        this.status = StatusOcorrencia.ABERTA;
    }

    public boolean pertenceA(Usuario usuario) {
        return usuario != null && autor.getId().equals(usuario.getId());
    }
}
