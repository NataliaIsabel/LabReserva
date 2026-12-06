package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** GET /api/laboratorios -> 200 (ADMIN vê também os inativos) */
public class ListarLaboratoriosCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        ctx.ok(ctx.usuario().isAdmin()
                ? ctx.servicos().laboratorios().listarTodos()
                : ctx.servicos().laboratorios().listarAtivos());
    }
}
