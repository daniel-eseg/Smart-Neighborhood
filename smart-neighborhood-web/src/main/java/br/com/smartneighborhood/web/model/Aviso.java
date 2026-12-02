package br.com.smartneighborhood.web.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

/** Comunicado oficial da administração (RU-01) que fica no histórico (RU-07). */
@Entity
@Table(name = "aviso")
@Getter
@Setter
@NoArgsConstructor
public class Aviso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String conteudo;

    /** Avisos importantes aparecem em destaque e no topo da lista. */
    @Column(nullable = false)
    private boolean importante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "autor_id")
    private Usuario autor;

    @Column(nullable = false)
    private LocalDateTime publicadoEm;

    public Aviso(String titulo, String conteudo, boolean importante, Usuario autor, LocalDateTime publicadoEm) {
        this.titulo = titulo;
        this.conteudo = conteudo;
        this.importante = importante;
        this.autor = autor;
        this.publicadoEm = publicadoEm;
    }
}
