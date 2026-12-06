package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.excecao.*;

/** L04: exceção da aplicação -> status HTTP. Usado pela API e pelas páginas. */
public final class MapeadorErros {
    private MapeadorErros() { }

    public static int status(Throwable e) {
        if (e instanceof DadosInvalidosException) return 400;
        if (e instanceof CredenciaisInvalidasException) return 401;
        if (e instanceof AcessoNegadoException) return 403;
        if (e instanceof NaoEncontradoException) return 404;
        if (e instanceof ConflitoHorarioException) return 409;
        if (e instanceof RegraNegocioException) return 422;
        return 500;
    }
}
