package br.edu.ifsp.labreserva.service.excecao;

/** Perfil sem permissão para a operação. HTTP 403. */
public class AcessoNegadoException extends AppException {
    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
