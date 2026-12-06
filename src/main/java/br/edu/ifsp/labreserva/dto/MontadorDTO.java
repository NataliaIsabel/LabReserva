package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * D04: ÚNICO ponto de conversão entre entidades e DTOs.
 * Usado pelos serviços; Commands e JSPs nunca convertem nada.
 */
public final class MontadorDTO {

    private static final DateTimeFormatter BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA_FLEX = DateTimeFormatter.ofPattern("H:mm");
    private static final DateTimeFormatter ROTULO_DIA = DateTimeFormatter.ofPattern("EEE dd/MM", Locale.forLanguageTag("pt-BR"));

    private MontadorDTO() { }

    // ---------------------------------------------------------------- usuário

    public static UsuarioLogadoDTO usuarioLogado(Usuario u) {
        return new UsuarioLogadoDTO(u.getId(), u.getNome(), u.getPerfil());
    }

    // ---------------------------------------------------------------- laboratório

    public static LaboratorioDTO laboratorio(Laboratorio l) {
        return new LaboratorioDTO(l.getId(), l.getCodigo(), l.getNome(), l.getCapacidade(), l.getRecursos(), l.isAtivo());
    }

    public static Laboratorio laboratorio(LaboratorioEntradaDTO in) {
        Laboratorio l = new Laboratorio();
        l.setCodigo(in.getCodigo() == null ? null : in.getCodigo().trim().toUpperCase());
        l.setNome(in.getNome() == null ? null : in.getNome().trim());
        l.setCapacidade(in.getCapacidade() == null ? 0 : in.getCapacidade());
        l.setRecursos(in.getRecursos() == null || in.getRecursos().isBlank() ? null : in.getRecursos().trim());
        l.setAtivo(in.getAtivo() == null || in.getAtivo());
        return l;
    }

    // ---------------------------------------------------------------- reserva

    /** Texto inválido vira null; o ReservaValidator transforma o null em mensagem. */
    public static Reserva reserva(ReservaEntradaDTO in) {
        Reserva r = new Reserva();
        r.setLaboratorioId(in.getLaboratorioId());
        r.setData(data(in.getData()));
        r.setHoraInicio(hora(in.getHoraInicio()));
        r.setHoraFim(hora(in.getHoraFim()));
        r.setParticipantes(in.getParticipantes() == null ? 0 : in.getParticipantes());
        r.setFinalidade(in.getFinalidade() == null ? null : in.getFinalidade().trim());
        return r;
    }

    public static ReservaDTO reserva(Reserva r, boolean cancelavel) {
        ReservaDTO d = new ReservaDTO();
        d.setId(r.getId());
        d.setLaboratorioId(r.getLaboratorioId());
        d.setLaboratorioCodigo(r.getLaboratorioCodigo());
        d.setLaboratorioNome(r.getLaboratorioNome());
        d.setUsuarioId(r.getUsuarioId());
        d.setUsuarioNome(r.getUsuarioNome());
        d.setData(r.getData().toString());
        d.setDataExibicao(r.getData().format(BR));
        d.setHoraInicio(hhmm(r.getHoraInicio()));
        d.setHoraFim(hhmm(r.getHoraFim()));
        d.setParticipantes(r.getParticipantes());
        d.setFinalidade(r.getFinalidade());
        d.setStatus(r.getStatus().name());
        d.setCriadaEm(r.getCriadaEm() == null ? null : r.getCriadaEm().toString());
        d.setGrupoRecorrencia(r.getGrupoRecorrencia());
        d.setCancelavel(cancelavel);
        return d;
    }

    /** D03: só datas e horas. Nada de nome, e-mail ou finalidade. */
    public static FaixaOcupadaDTO faixa(Reserva r) {
        return new FaixaOcupadaDTO(r.getData().toString(), hhmm(r.getHoraInicio()), hhmm(r.getHoraFim()));
    }

    /**
     * Grade da página /agenda: linhas = horas (07 a 22), colunas = segunda a sexta.
     * @param mostrarNomes admin vê quem reservou; os demais veem só "Ocupado"
     */
    public static AgendaSemanaDTO agendaSemana(LaboratorioDTO lab, LocalDate segunda, List<Reserva> reservas,
                                               long usuarioId, boolean mostrarNomes) {
        List<AgendaSemanaDTO.Dia> dias = new ArrayList<>();
        for (int d = 0; d < 5; d++) {
            LocalDate dia = segunda.plusDays(d);
            dias.add(new AgendaSemanaDTO.Dia(dia.toString(), dia.format(ROTULO_DIA)));
        }
        List<AgendaSemanaDTO.Linha> linhas = new ArrayList<>();
        for (int h = 7; h < 23; h++) {
            LocalTime hora = LocalTime.of(h, 0);
            List<AgendaSemanaDTO.Celula> celulas = new ArrayList<>();
            for (int d = 0; d < 5; d++) {
                LocalDate dia = segunda.plusDays(d);
                Reserva ocupante = null;
                for (Reserva r : reservas) {
                    if (r.getData().equals(dia) && !hora.isBefore(r.getHoraInicio()) && hora.isBefore(r.getHoraFim())) {
                        ocupante = r;
                        break;
                    }
                }
                if (ocupante == null) {
                    celulas.add(new AgendaSemanaDTO.Celula("LIVRE", "", false));
                } else {
                    boolean minha = ocupante.getUsuarioId() == usuarioId;
                    String quem = minha ? "Sua reserva" : (mostrarNomes ? ocupante.getUsuarioNome() : "Ocupado");
                    String status = ocupante.getStatus() == StatusReserva.PENDENTE ? "pendente" : "confirmada";
                    celulas.add(new AgendaSemanaDTO.Celula(ocupante.getStatus().name(), quem + " (" + status + ")", minha));
                }
            }
            linhas.add(new AgendaSemanaDTO.Linha(hhmm(hora), celulas));
        }
        return new AgendaSemanaDTO(lab, segunda.toString(), segunda.plusDays(4).toString(),
                segunda.minusWeeks(1).toString(), segunda.plusWeeks(1).toString(), dias, linhas);
    }

    // ---------------------------------------------------------------- conversões de texto

    public static LocalDate data(String texto) {
        if (texto == null || texto.isBlank()) return null;
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static LocalTime hora(String texto) {
        if (texto == null || texto.isBlank()) return null;
        String t = texto.trim();
        try {
            return LocalTime.parse(t);
        } catch (DateTimeParseException e) {
            try {
                return LocalTime.parse(t, HORA_FLEX);
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    private static String hhmm(LocalTime t) {
        return String.format("%02d:%02d", t.getHour(), t.getMinute());
    }
}
