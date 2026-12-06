package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** DELETE /api/reservas/{id} -> 204 | 403 | 404 | 422 */
public class CancelarReservaCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        ctx.servicos().reservas().cancelar(ctx.usuario(), ctx.idDoCaminho());
        ctx.semConteudo();
    }
}
