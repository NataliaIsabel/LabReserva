package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** PATCH /api/reservas/{id}/recusar -> 204 | 403 | 404 */
public class RecusarReservaCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        ctx.servicos().reservas().recusar(ctx.usuario(), ctx.idDoCaminho());
        ctx.semConteudo();
    }
}
