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

@Entity
@Table(name = "opcao_enquete")
@Getter
@Setter
@NoArgsConstructor
public class OpcaoEnquete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String texto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "enquete_id")
    private Enquete enquete;

    public OpcaoEnquete(String texto, Enquete enquete) {
        this.texto = texto;
        this.enquete = enquete;
    }
}
