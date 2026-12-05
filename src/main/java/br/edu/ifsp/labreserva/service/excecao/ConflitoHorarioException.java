package br.edu.ifsp.labreserva.service.excecao;

/** Conflito de horário com outra reserva ativa. HTTP 409. */
public class ConflitoHorarioException extends AppException {
    public ConflitoHorarioException(String mensagem) {
        super(mensagem);
    }
}
