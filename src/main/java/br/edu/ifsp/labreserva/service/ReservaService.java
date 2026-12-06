package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.AgendaPublicaDTO;
import br.edu.ifsp.labreserva.dto.AgendaSemanaDTO;
import br.edu.ifsp.labreserva.dto.ReservaDTO;
import br.edu.ifsp.labreserva.dto.ReservaEntradaDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;

import java.time.LocalDate;
import java.util.List;

/** L01: todas as operações de reserva. Todas recebem o usuário autenticado (L03). */
public interface ReservaService {

    ReservaDTO reservar(UsuarioLogadoDTO usuario, ReservaEntradaDTO dados);

    List<ReservaDTO> reservarRecorrente(UsuarioLogadoDTO usuario, ReservaEntradaDTO dados);

    void cancelar(UsuarioLogadoDTO usuario, long reservaId);

    void aprovar(UsuarioLogadoDTO usuario, long reservaId);

    void recusar(UsuarioLogadoDTO usuario, long reservaId);

    /** Grade da semana que contém {@code dataReferencia}. laboratorioId nulo = primeiro ativo. */
    AgendaSemanaDTO agenda(UsuarioLogadoDTO usuario, Long laboratorioId, LocalDate dataReferencia);

    /** D03: sem login; usuario pode ser null. */
    AgendaPublicaDTO agendaPublica(String codigoLaboratorio, LocalDate dataReferencia);

    List<ReservaDTO> minhasReservas(UsuarioLogadoDTO usuario);

    List<ReservaDTO> pendentes(UsuarioLogadoDTO usuario);

    /** Usuário comum: as suas. ADMIN: todas, com filtros opcionais. */
    List<ReservaDTO> listar(UsuarioLogadoDTO usuario, String status, Long laboratorioId);
}
