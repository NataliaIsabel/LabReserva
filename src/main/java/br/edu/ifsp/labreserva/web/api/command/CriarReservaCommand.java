package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** POST /api/reservas -> 201 | 400 | 409 | 422 */
public class CriarReservaCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        Reserva r = ctx.corpo(Reserva.class);
        ctx.criado(ctx.servicos().reservas().reservar(ctx.usuario(), r));
    }
}
