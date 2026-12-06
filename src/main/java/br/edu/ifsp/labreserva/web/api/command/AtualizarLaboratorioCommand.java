package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** PUT /api/laboratorios/{id} -> 200 | 400 | 403 | 404 */
public class AtualizarLaboratorioCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        long id = ctx.idDoCaminho();
        Laboratorio lab = ctx.corpo(Laboratorio.class);
        lab.setId(id);
        ctx.ok(ctx.servicos().laboratorios().atualizar(lab));
    }
}
