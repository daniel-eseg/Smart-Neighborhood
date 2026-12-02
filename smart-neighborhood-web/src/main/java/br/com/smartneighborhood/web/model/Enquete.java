package br.com.smartneighborhood.web.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Votação para decisões coletivas da comunidade (RU-05). */
@Entity
@Table(name = "enquete")
@Getter
@Setter
@NoArgsConstructor
public class Enquete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String pergunta;

    @Column(length = 500)
    private String descricao;

    /** Depois desta data/hora a enquete não aceita mais votos. */
    @Column(nullable = false)
    private LocalDateTime encerraEm;

    /** Encerrada antes do prazo por um administrador ou moderador. */
    @Column(nullable = false)
    private boolean encerradaManualmente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "criada_por_id")
    private Usuario criadaPor;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    @OneToMany(mappedBy = "enquete", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("id")
    private List<OpcaoEnquete> opcoes = new ArrayList<>();

    public Enquete(String pergunta, String descricao, LocalDateTime encerraEm, Usuario criadaPor, LocalDateTime criadaEm) {
        this.pergunta = pergunta;
        this.descricao = descricao;
        this.encerraEm = encerraEm;
        this.criadaPor = criadaPor;
        this.criadaEm = criadaEm;
    }

    public void adicionarOpcao(String texto) {
        opcoes.add(new OpcaoEnquete(texto, this));
    }

    public boolean isAberta(LocalDateTime agora) {
        return !encerradaManualmente && agora.isBefore(encerraEm);
    }
}
