package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** PATCH /api/reservas/{id}/aprovar -> 204 | 403 | 404 | 409 */
public class AprovarReservaCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        ctx.servicos().reservas().aprovar(ctx.usuario(), ctx.idDoCaminho());
        ctx.semConteudo();
    }
}
