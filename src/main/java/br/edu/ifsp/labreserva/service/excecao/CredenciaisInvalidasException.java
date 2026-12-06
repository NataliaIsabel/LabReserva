package br.edu.ifsp.labreserva.service.excecao;

/** Login falhou (mesma mensagem para e-mail ou senha errados). HTTP 401. */
public class CredenciaisInvalidasException extends AppException {
    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }
}
