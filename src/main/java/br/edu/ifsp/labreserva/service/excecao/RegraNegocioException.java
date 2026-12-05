package br.edu.ifsp.labreserva.service.excecao;

/** Regra de negócio violada (antecedência, duração, limite, prazo...). HTTP 422. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
