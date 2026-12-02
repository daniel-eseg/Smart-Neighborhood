package br.com.smartneighborhood.web.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Voto de um usuário em uma enquete. A restrição UNIQUE (enquete, usuario) garante no banco
 * a regra "um voto por usuário" (RU-05), mesmo que dois cliques cheguem ao mesmo tempo.
 */
@Entity
@Table(name = "voto", uniqueConstraints = @UniqueConstraint(columnNames = {"enquete_id", "usuario_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Voto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "enquete_id")
    private Enquete enquete;

    @ManyToOne(optional = false)
    @JoinColumn(name = "opcao_id")
    private OpcaoEnquete opcao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime votadoEm;

    public Voto(Enquete enquete, OpcaoEnquete opcao, Usuario usuario, LocalDateTime votadoEm) {
        this.enquete = enquete;
        this.opcao = opcao;
        this.usuario = usuario;
        this.votadoEm = votadoEm;
    }
}
