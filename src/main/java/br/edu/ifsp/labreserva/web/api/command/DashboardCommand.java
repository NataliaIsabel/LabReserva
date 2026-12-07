package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.listener.SessaoListener;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** GET /api/dashboard?data= -> 200 | 403 */
public class DashboardCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        ctx.ok(ctx.servicos().dashboard().montar(ctx.usuario(), ctx.queryData("data"), SessaoListener.usuariosOnline()));
    }
}
