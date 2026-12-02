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

/** Reserva de um espaço comum por um morador (RU-04), sem conflito de horário (RS-05). */
@Entity
@Table(name = "reserva")
@Getter
@Setter
@NoArgsConstructor
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "espaco_id")
    private Espaco espaco;

    @ManyToOne(optional = false)
    @JoinColumn(name = "morador_id")
    private Usuario morador;

    @Column(nullable = false)
    private LocalDateTime inicio;

    @Column(nullable = false)
    private LocalDateTime fim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusReserva status;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    private LocalDateTime canceladaEm;

    public Reserva(Espaco espaco, Usuario morador, LocalDateTime inicio, LocalDateTime fim, LocalDateTime criadaEm) {
        this.espaco = espaco;
        this.morador = morador;
        this.inicio = inicio;
        this.fim = fim;
        this.criadaEm = criadaEm;
        this.status = StatusReserva.CONFIRMADA;
    }

    public boolean isConfirmada() {
        return status == StatusReserva.CONFIRMADA;
    }

    public boolean pertenceA(Usuario usuario) {
        return usuario != null && morador.getId().equals(usuario.getId());
    }
}
