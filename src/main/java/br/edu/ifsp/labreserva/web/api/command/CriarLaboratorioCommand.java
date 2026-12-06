package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** POST /api/laboratorios -> 201 | 400 | 403 */
public class CriarLaboratorioCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        Laboratorio lab = ctx.corpo(Laboratorio.class);
        ctx.criado(ctx.servicos().laboratorios().criar(lab));
    }
}
