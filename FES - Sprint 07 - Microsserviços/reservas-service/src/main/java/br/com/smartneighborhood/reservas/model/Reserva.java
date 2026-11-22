package br.com.smartneighborhood.reservas.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "espaco_id")
    private Espaco espaco;

    /** Referencia ao usuario (dono do dado: usuarios-service). Nao ha FK entre bancos. */
    @Column(nullable = false)
    private Long moradorId;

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

    protected Reserva() {
        // exigido pelo JPA
    }

    public Reserva(Espaco espaco, Long moradorId, LocalDateTime inicio, LocalDateTime fim, LocalDateTime criadaEm) {
        this.espaco = espaco;
        this.moradorId = moradorId;
        this.inicio = inicio;
        this.fim = fim;
        this.criadaEm = criadaEm;
        this.status = StatusReserva.CONFIRMADA;
    }

    /**
     * Dois intervalos [inicio, fim) se sobrepoem quando um comeca antes do outro terminar.
     * Horarios encostados (fim de uma = inicio da outra) NAO conflitam.
     */
    public boolean sobrepoe(LocalDateTime outroInicio, LocalDateTime outroFim) {
        return this.inicio.isBefore(outroFim) && outroInicio.isBefore(this.fim);
    }

    public boolean isConfirmada() {
        return status == StatusReserva.CONFIRMADA;
    }

    public void cancelar(LocalDateTime quando) {
        this.status = StatusReserva.CANCELADA;
        this.canceladaEm = quando;
    }

    public boolean pertenceA(Long usuarioId) {
        return moradorId.equals(usuarioId);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Espaco getEspaco() { return espaco; }
    public Long getMoradorId() { return moradorId; }
    public LocalDateTime getInicio() { return inicio; }
    public LocalDateTime getFim() { return fim; }
    public StatusReserva getStatus() { return status; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public LocalDateTime getCanceladaEm() { return canceladaEm; }
}
