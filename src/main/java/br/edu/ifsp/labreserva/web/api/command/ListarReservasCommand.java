package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** GET /api/reservas?status=&laboratorio= -> 200 (usuário: as suas; ADMIN: todas, com filtros) */
public class ListarReservasCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        ctx.ok(ctx.servicos().reservas().listar(ctx.usuario(), ctx.query("status"), ctx.queryLong("laboratorio")));
    }
}
