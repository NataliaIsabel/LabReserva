package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.web.Sessao;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** POST /api/auth/logout -> 204 */
public class LogoutCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        Sessao.encerrar(ctx.req());
        ctx.semConteudo();
    }
}
