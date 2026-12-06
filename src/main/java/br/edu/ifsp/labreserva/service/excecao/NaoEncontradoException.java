package br.edu.ifsp.labreserva.service.excecao;

/** Recurso inexistente. HTTP 404. */
public class NaoEncontradoException extends AppException {
    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
