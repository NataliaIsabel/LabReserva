package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.dto.ReservaEntradaDTO;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** POST /api/reservas/recorrentes -> 201 | 400 | 403 | 409 | 422 */
public class CriarReservaRecorrenteCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        ReservaEntradaDTO in = ctx.corpo(ReservaEntradaDTO.class);
        ctx.criado(ctx.servicos().reservas().reservarRecorrente(ctx.usuario(), in));
    }
}
