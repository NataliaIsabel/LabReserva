package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.service.excecao.NaoEncontradoException;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** GET /api/publico/agenda?lab=LAB01&data=AAAA-MM-DD -> 200 | 404 (sem login; D03) */
public class AgendaPublicaCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        String lab = ctx.query("lab");
        if (lab == null) throw new NaoEncontradoException("Informe o laboratório: ?lab=LAB01");
        ctx.ok(ctx.servicos().reservas().agendaPublica(lab, ctx.queryData("data")));
    }
}
