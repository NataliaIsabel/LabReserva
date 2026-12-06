package br.edu.ifsp.labreserva.validator;

import br.edu.ifsp.labreserva.model.Reserva;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * W02: regras de FORMATO da reserva (seção 2). Devolve todas as mensagens de uma vez.
 * Regras que dependem do banco, do perfil ou do relógio (capacidade, antecedência,
 * duração por perfil, conflito...) são de negócio e ficam no ReservaService (422/409).
 */
public class ReservaValidator {

    public static final int FINALIDADE_MIN = 5;
    public static final int FINALIDADE_MAX = 200;
    public static final int SEMANAS_MIN = 2;
    public static final int SEMANAS_MAX = 8;

    public List<String> validar(Reserva r) {
        List<String> erros = new ArrayList<>();
        if (r.getLaboratorioId() == null) {
            erros.add("Selecione um laboratório.");
        }
        if (r.getData() == null) {
            erros.add("Informe uma data válida (AAAA-MM-DD).");
        }
        validarHora(r.getHoraInicio(), "início", erros);
        validarHora(r.getHoraFim(), "fim", erros);
        if (r.getHoraInicio() != null && r.getHoraFim() != null && !r.getHoraFim().isAfter(r.getHoraInicio())) {
            erros.add("A hora de fim deve ser depois da hora de início.");
        }
        if (r.getParticipantes() < 1) {
            erros.add("O número de participantes deve ser pelo menos 1.");
        }
        String f = r.getFinalidade() == null ? "" : r.getFinalidade().trim();
        if (f.length() < FINALIDADE_MIN || f.length() > FINALIDADE_MAX) {
            erros.add("A finalidade é obrigatória e deve ter de " + FINALIDADE_MIN + " a " + FINALIDADE_MAX + " caracteres.");
        }
        return erros;
    }

    /** Recorrência: de 2 a 8 semanas. */
    public List<String> validarSemanas(Integer semanas) {
        List<String> erros = new ArrayList<>();
        if (semanas == null || semanas < SEMANAS_MIN || semanas > SEMANAS_MAX) {
            erros.add("A recorrência deve ter de " + SEMANAS_MIN + " a " + SEMANAS_MAX + " semanas.");
        }
        return erros;
    }

    private void validarHora(LocalTime hora, String nome, List<String> erros) {
        if (hora == null) {
            erros.add("Informe uma hora de " + nome + " válida (HH:00).");
        } else if (hora.getMinute() != 0 || hora.getSecond() != 0) {
            erros.add("A hora de " + nome + " deve ser uma hora cheia (ex.: 08:00).");
        }
    }
}
