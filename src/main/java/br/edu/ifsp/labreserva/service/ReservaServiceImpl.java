package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.LaboratorioDAO;
import br.edu.ifsp.labreserva.dao.ReservaDAO;
import br.edu.ifsp.labreserva.dto.*;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.service.excecao.*;
import br.edu.ifsp.labreserva.validator.ReservaValidator;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * L01/L02: todas as regras da seção 2. Page Controllers, Commands e o importador
 * só chamam estes métodos.
 */
public class ReservaServiceImpl implements ReservaService {

    static final LocalTime ABERTURA = LocalTime.of(7, 0);
    static final LocalTime FECHAMENTO = LocalTime.of(23, 0);
    static final int ANTECEDENCIA_MAX_DIAS = 30;
    static final int LIMITE_FUTURAS_ALUNO = 2;

    private final ConnectionFactory fabrica;
    private final Clock relogio;
    private final ReservaDAO reservaDAO = new ReservaDAO();
    private final LaboratorioDAO laboratorioDAO = new LaboratorioDAO();
    private final ReservaValidator validator = new ReservaValidator();

    public ReservaServiceImpl(ConnectionFactory fabrica, Clock relogio) {
        this.fabrica = fabrica;
        this.relogio = relogio;
    }

    // =====================================================================
    // Criar reserva avulsa (J05)
    // =====================================================================
    @Override
    public ReservaDTO reservar(UsuarioLogadoDTO usuario, ReservaEntradaDTO dados) {
        Permissoes.exigirLogado(usuario);
        Reserva r = MontadorDTO.reserva(dados);
        exigirValida(validator.validar(r));                        // 400
        r.setUsuarioId(usuario.getId());
        r.setUsuarioNome(usuario.getNome());
        r.setStatus(usuario.getPerfil() == Perfil.ALUNO ? StatusReserva.PENDENTE : StatusReserva.CONFIRMADA);

        return Transacao.executar(fabrica, c -> {
            // 1º comando da transação: trava o laboratório (fila por laboratório)
            Laboratorio lab = travarLaboratorio(c, r.getLaboratorioId());       // 404
            List<String> violacoes = regras(r, lab, usuario.getPerfil(), true);
            if (usuario.getPerfil() == Perfil.ALUNO
                    && reservaDAO.contarFuturasAtivas(c, usuario.getId(), agora()) >= LIMITE_FUTURAS_ALUNO) {
                violacoes.add("Alunos podem ter no máximo " + LIMITE_FUTURAS_ALUNO + " reservas futuras ativas.");
            }
            if (!violacoes.isEmpty()) throw new RegraNegocioException(String.join(" ", violacoes));   // 422

            if (!reservaDAO.sobrepostas(c, lab.getId(), r.getData(), r.getHoraInicio(), r.getHoraFim(), null).isEmpty()) {
                throw new ConflitoHorarioException("Conflito de horário: o " + lab.getCodigo() + " já tem reserva entre "
                        + r.getHoraInicio() + " e " + r.getHoraFim() + " em " + r.getData() + ".");       // 409
            }
            reservaDAO.inserir(c, r);
            r.setLaboratorioCodigo(lab.getCodigo());
            r.setLaboratorioNome(lab.getNome());
            return MontadorDTO.reserva(r, podeCancelar(usuario, r));
        });
    }

    // =====================================================================
    // Reserva recorrente: tudo ou nada (J06)
    // =====================================================================
    @Override
    public List<ReservaDTO> reservarRecorrente(UsuarioLogadoDTO usuario, ReservaEntradaDTO dados) {
        Permissoes.exigirLogado(usuario);
        if (!usuario.getPerfil().podeReservaRecorrente()) {
            throw new AcessoNegadoException("Reserva recorrente é permitida apenas para professor ou administrador."); // 403
        }
        Reserva base = MontadorDTO.reserva(dados);
        List<String> erros = validator.validar(base);
        erros.addAll(validator.validarSemanas(dados.getSemanas()));
        exigirValida(erros);
        base.setUsuarioId(usuario.getId());
        base.setUsuarioNome(usuario.getNome());
        base.setStatus(StatusReserva.CONFIRMADA);
        base.setGrupoRecorrencia(UUID.randomUUID().toString());
        int semanas = dados.getSemanas();

        return Transacao.executar(fabrica, c -> {
            Laboratorio lab = travarLaboratorio(c, base.getLaboratorioId());
            List<Reserva> ocorrencias = new ArrayList<>();
            Map<LocalDate, String> falhasRegra = new LinkedHashMap<>();
            List<LocalDate> falhasConflito = new ArrayList<>();

            for (int i = 0; i < semanas; i++) {
                Reserva occ = base.copiar();
                occ.setData(base.getData().plusWeeks(i));
                // Decisão documentada no README: o limite de 30 dias vale para a 1ª ocorrência
                List<String> v = regras(occ, lab, usuario.getPerfil(), i == 0);
                if (!v.isEmpty()) {
                    falhasRegra.put(occ.getData(), String.join(" ", v));
                } else if (!reservaDAO.sobrepostas(c, lab.getId(), occ.getData(), occ.getHoraInicio(), occ.getHoraFim(), null).isEmpty()) {
                    falhasConflito.add(occ.getData());
                }
                ocorrencias.add(occ);
            }

            if (!falhasRegra.isEmpty()) {
                StringBuilder sb = new StringBuilder("Nenhuma reserva foi criada. Datas que violam regras: ");
                falhasRegra.forEach((d, m) -> sb.append(d).append(" (").append(m).append(") "));
                if (!falhasConflito.isEmpty()) sb.append("Datas com conflito de horário: ").append(falhasConflito).append('.');
                throw new RegraNegocioException(sb.toString().trim());                          // 422
            }
            if (!falhasConflito.isEmpty()) {
                throw new ConflitoHorarioException("Nenhuma reserva foi criada. Datas com conflito de horário: "
                        + falhasConflito + ".");                                                 // 409
            }

            List<ReservaDTO> criadas = new ArrayList<>();
            for (Reserva occ : ocorrencias) {
                reservaDAO.inserir(c, occ);    // se um INSERT falhar, Transacao faz rollback de todos
                occ.setLaboratorioCodigo(lab.getCodigo());
                occ.setLaboratorioNome(lab.getNome());
                criadas.add(MontadorDTO.reserva(occ, podeCancelar(usuario, occ)));
            }
            return criadas;
        });
    }

    // =====================================================================
    // Cancelar (regra 6)
    // =====================================================================
    @Override
    public void cancelar(UsuarioLogadoDTO usuario, long reservaId) {
        Permissoes.exigirLogado(usuario);
        Transacao.executar(fabrica, c -> {
            Reserva r = buscar(c, reservaId);
            boolean dono = r.getUsuarioId() == usuario.getId();
            if (!dono && !usuario.isAdmin()) {
                throw new AcessoNegadoException("Você só pode cancelar as suas reservas.");          // 403
            }
            if (!r.getStatus().isAtiva()) {
                throw new RegraNegocioException("Só é possível cancelar reservas pendentes ou confirmadas.");
            }
            if (!usuario.isAdmin() && !agora().isBefore(r.getInicio().minusHours(1))) {
                throw new RegraNegocioException("O prazo para cancelar terminou (até 1 hora antes do início). "
                        + "Procure o administrador.");                                               // 422
            }
            reservaDAO.atualizarStatus(c, reservaId, StatusReserva.CANCELADA);
            return null;
        });
    }

    // =====================================================================
    // Aprovar (J07) e recusar (regra 7)
    // =====================================================================
    @Override
    public void aprovar(UsuarioLogadoDTO usuario, long reservaId) {
        Permissoes.exigirAdmin(usuario);
        Transacao.executar(fabrica, c -> {
            Reserva r = buscar(c, reservaId);
            travarLaboratorio(c, r.getLaboratorioId());
            exigirPendente(r);
            if (!r.getInicio().isAfter(agora())) {
                throw new RegraNegocioException("Não é possível aprovar uma reserva cujo horário já passou.");
            }
            // verifica de novo, na mesma transação da mudança de status
            boolean conflitaComConfirmada = reservaDAO
                    .sobrepostas(c, r.getLaboratorioId(), r.getData(), r.getHoraInicio(), r.getHoraFim(), r.getId())
                    .stream().anyMatch(o -> o.getStatus() == StatusReserva.CONFIRMADA);
            if (conflitaComConfirmada) {
                throw new ConflitoHorarioException("A reserva " + reservaId
                        + " conflita com uma reserva já confirmada e não pode ser aprovada.");       // 409
            }
            reservaDAO.atualizarStatus(c, reservaId, StatusReserva.CONFIRMADA);
            return null;
        });
    }

    @Override
    public void recusar(UsuarioLogadoDTO usuario, long reservaId) {
        Permissoes.exigirAdmin(usuario);
        Transacao.executar(fabrica, c -> {
            Reserva r = buscar(c, reservaId);
            exigirPendente(r);
            reservaDAO.atualizarStatus(c, reservaId, StatusReserva.RECUSADA);
            return null;
        });
    }

    // =====================================================================
    // Consultas
    // =====================================================================
    @Override
    public AgendaSemanaDTO agenda(UsuarioLogadoDTO usuario, Long laboratorioId, LocalDate dataReferencia) {
        Permissoes.exigirLogado(usuario);
        LocalDate segunda = segundaDaSemana(dataReferencia);
        return Transacao.ler(fabrica, c -> {
            Laboratorio lab;
            if (laboratorioId == null) {
                lab = laboratorioDAO.listar(c, true).stream().findFirst()
                        .orElseThrow(() -> new NaoEncontradoException("Nenhum laboratório ativo cadastrado."));
            } else {
                lab = laboratorioDAO.buscarPorId(c, laboratorioId)
                        .orElseThrow(() -> new NaoEncontradoException("Laboratório " + laboratorioId + " não encontrado."));
            }
            List<Reserva> reservas = reservaDAO.agenda(c, lab.getId(), segunda, segunda.plusDays(4));
            return MontadorDTO.agendaSemana(MontadorDTO.laboratorio(lab), segunda, reservas,
                    usuario.getId(), usuario.isAdmin());
        });
    }

    @Override
    public AgendaPublicaDTO agendaPublica(String codigoLaboratorio, LocalDate dataReferencia) {
        String codigo = codigoLaboratorio == null ? "" : codigoLaboratorio.trim().toUpperCase();
        LocalDate segunda = segundaDaSemana(dataReferencia);
        return Transacao.ler(fabrica, c -> {
            Laboratorio lab = laboratorioDAO.buscarPorCodigo(c, codigo)
                    .orElseThrow(() -> new NaoEncontradoException("Laboratório " + codigo + " não encontrado."));
            List<FaixaOcupadaDTO> faixas = reservaDAO.agenda(c, lab.getId(), segunda, segunda.plusDays(4))
                    .stream().map(MontadorDTO::faixa).toList();
            return new AgendaPublicaDTO(lab.getCodigo(), lab.getNome(), segunda.toString(),
                    segunda.plusDays(4).toString(), faixas);
        });
    }

    @Override
    public List<ReservaDTO> minhasReservas(UsuarioLogadoDTO usuario) {
        Permissoes.exigirLogado(usuario);
        return converter(usuario, Transacao.ler(fabrica, c -> reservaDAO.doUsuario(c, usuario.getId())));
    }

    @Override
    public List<ReservaDTO> pendentes(UsuarioLogadoDTO usuario) {
        Permissoes.exigirAdmin(usuario);
        return converter(usuario, Transacao.ler(fabrica, reservaDAO::pendentes));
    }

    @Override
    public List<ReservaDTO> listar(UsuarioLogadoDTO usuario, String status, Long laboratorioId) {
        Permissoes.exigirLogado(usuario);
        if (!usuario.isAdmin()) return minhasReservas(usuario);
        StatusReserva filtro = null;
        if (status != null && !status.isBlank()) {
            try {
                filtro = StatusReserva.valueOf(status.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new DadosInvalidosException("Status inválido: " + status + ". Use PENDENTE, CONFIRMADA, RECUSADA ou CANCELADA.");
            }
        }
        StatusReserva f = filtro;
        return converter(usuario, Transacao.ler(fabrica, c -> reservaDAO.listarComFiltros(c, f, laboratorioId)));
    }

    // =====================================================================
    // Regras e auxiliares
    // =====================================================================

    /** Regras de negócio da seção 2 que não dependem de outras reservas (422). */
    private List<String> regras(Reserva r, Laboratorio lab, Perfil perfil, boolean verificarLimiteDias) {
        List<String> v = new ArrayList<>();
        if (!lab.isAtivo()) {
            v.add("O laboratório " + lab.getCodigo() + " está inativo e não recebe reservas.");
        }
        DayOfWeek dia = r.getData().getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            v.add("Os laboratórios funcionam de segunda a sexta.");
        }
        if (r.getHoraInicio().isBefore(ABERTURA) || r.getHoraFim().isAfter(FECHAMENTO)) {
            v.add("O horário de funcionamento é das 07:00 às 23:00.");
        }
        if (r.getDuracaoHoras() > perfil.duracaoMaximaHoras()) {
            v.add("A duração máxima de uma reserva para " + perfil + " é de " + perfil.duracaoMaximaHoras() + " h.");
        }
        LocalDateTime agora = agora();
        if (!r.getInicio().isAfter(agora)) {
            v.add("A reserva deve começar numa data e hora futuras.");
        } else if (verificarLimiteDias && r.getData().isAfter(agora.toLocalDate().plusDays(ANTECEDENCIA_MAX_DIAS))) {
            v.add("A reserva pode ser feita com no máximo " + ANTECEDENCIA_MAX_DIAS + " dias de antecedência.");
        }
        if (r.getParticipantes() > lab.getCapacidade()) {
            v.add("O " + lab.getCodigo() + " comporta no máximo " + lab.getCapacidade() + " participantes.");
        }
        return v;
    }

    /** Regra 6, usada para mostrar ou esconder o botão "cancelar". */
    private boolean podeCancelar(UsuarioLogadoDTO u, Reserva r) {
        if (!r.getStatus().isAtiva()) return false;
        if (u.isAdmin()) return true;
        return r.getUsuarioId() == u.getId() && agora().isBefore(r.getInicio().minusHours(1));
    }

    private List<ReservaDTO> converter(UsuarioLogadoDTO u, List<Reserva> reservas) {
        return reservas.stream().map(r -> MontadorDTO.reserva(r, podeCancelar(u, r))).toList();
    }

    private Laboratorio travarLaboratorio(Connection c, long id) throws SQLException {
        return laboratorioDAO.buscarParaReserva(c, id)
                .orElseThrow(() -> new NaoEncontradoException("Laboratório " + id + " não encontrado."));
    }

    private Reserva buscar(Connection c, long id) throws SQLException {
        return reservaDAO.buscarPorId(c, id)
                .orElseThrow(() -> new NaoEncontradoException("Reserva " + id + " não encontrada."));
    }

    private void exigirPendente(Reserva r) {
        if (r.getStatus() != StatusReserva.PENDENTE) {
            throw new RegraNegocioException("A reserva " + r.getId() + " não está pendente (status: " + r.getStatus() + ").");
        }
    }

    private void exigirValida(List<String> erros) {
        if (!erros.isEmpty()) throw new DadosInvalidosException(erros);
    }

    private LocalDateTime agora() {
        return LocalDateTime.now(relogio);
    }

    static LocalDate segundaDaSemana(LocalDate referencia) {
        LocalDate d = referencia == null ? LocalDate.now() : referencia;
        return d.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}
