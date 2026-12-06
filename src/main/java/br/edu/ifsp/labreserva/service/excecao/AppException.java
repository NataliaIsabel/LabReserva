package br.edu.ifsp.labreserva.service.excecao;

/**
 * L04: base das exceções da aplicação. Os clientes (Page Controllers, Commands, CLI)
 * capturam estas exceções; o mapeamento para HTTP fica em web.api.MapeadorErros.
 */
public abstract class AppException extends RuntimeException {
    protected AppException(String mensagem) {
        super(mensagem);
    }
}
