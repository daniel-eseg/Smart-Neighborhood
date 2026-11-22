package br.com.smartneighborhood.reservas.repository;

import br.com.smartneighborhood.reservas.model.Reserva;
import br.com.smartneighborhood.reservas.model.StatusReserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByEspacoIdAndStatus(Long espacoId, StatusReserva status);

    List<Reserva> findByEspacoIdOrderByInicioAsc(Long espacoId);

    List<Reserva> findByMoradorIdOrderByInicioAsc(Long moradorId);

    List<Reserva> findAllByOrderByInicioAsc();
}
