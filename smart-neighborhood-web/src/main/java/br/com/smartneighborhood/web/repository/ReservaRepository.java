package br.com.smartneighborhood.web.repository;

import br.com.smartneighborhood.web.model.Espaco;
import br.com.smartneighborhood.web.model.Reserva;
import br.com.smartneighborhood.web.model.StatusReserva;
import br.com.smartneighborhood.web.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    /**
     * Conflito de horário (RS-05): existe reserva CONFIRMADA do mesmo espaço que se sobrepõe a [inicio, fim)?
     * Horários encostados (14h-18h e 18h-22h) não são conflito.
     */
    @Query("""
            select count(r) > 0 from Reserva r
            where r.espaco = :espaco
              and r.status = br.com.smartneighborhood.web.model.StatusReserva.CONFIRMADA
              and r.inicio < :fim
              and r.fim > :inicio
            """)
    boolean existeConflito(@Param("espaco") Espaco espaco,
                           @Param("inicio") LocalDateTime inicio,
                           @Param("fim") LocalDateTime fim);

    /** Agenda: reservas que ainda não terminaram, em ordem de início. */
    List<Reserva> findByFimAfterOrderByInicioAsc(LocalDateTime agora);

    List<Reserva> findByMoradorOrderByInicioDesc(Usuario morador);

    long countByStatusAndFimAfter(StatusReserva status, LocalDateTime agora);

    long countByStatus(StatusReserva status);
}
