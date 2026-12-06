package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** POST /api/laboratorios -> 201 | 400 | 403 */
public class CriarLaboratorioCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        LaboratorioEntradaDTO in = ctx.corpo(LaboratorioEntradaDTO.class);
        ctx.criado(ctx.servicos().laboratorios().criar(ctx.usuario(), in));
    }
}
