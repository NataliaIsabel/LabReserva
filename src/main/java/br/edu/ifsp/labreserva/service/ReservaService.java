package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.Reserva;

import java.time.LocalDate;
import java.util.List;

/** L01: todas as operações de reserva. Todas recebem o usuário autenticado (L03). */
public interface ReservaService {

    Reserva reservar(UsuarioLogadoDTO usuario, Reserva reserva);

    List<Reserva> reservarRecorrente(UsuarioLogadoDTO usuario, Reserva base, Integer semanas);

    void cancelar(UsuarioLogadoDTO usuario, long reservaId);

    void aprovar(UsuarioLogadoDTO usuario, long reservaId);

    void recusar(UsuarioLogadoDTO usuario, long reservaId);

    /** Reservas ativas do laboratório entre as datas (grade da agenda). */
    List<Reserva> agenda(UsuarioLogadoDTO usuario, long laboratorioId, LocalDate de, LocalDate ate);

    List<Reserva> minhasReservas(UsuarioLogadoDTO usuario);

    List<Reserva> pendentes(UsuarioLogadoDTO usuario);

    /** Usuário comum: as suas. ADMIN: todas, com filtros opcionais. */
    List<Reserva> listar(UsuarioLogadoDTO usuario, String status, Long laboratorioId);
}
