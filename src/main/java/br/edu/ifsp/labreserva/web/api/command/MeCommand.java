package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** GET /api/auth/me -> 200 | 401 (o 401 sai do FiltroAutenticacao) */
public class MeCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        ctx.ok(ctx.usuario());
    }
}
