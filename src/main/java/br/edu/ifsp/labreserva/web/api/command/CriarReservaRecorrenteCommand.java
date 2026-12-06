package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.web.api.RespostaJson;
import com.google.gson.JsonObject;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** POST /api/reservas/recorrentes -> 201 | 400 | 403 | 409 | 422 */
public class CriarReservaRecorrenteCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        JsonObject in = ctx.corpoJson();
        Reserva base = RespostaJson.GSON.fromJson(in, Reserva.class);
        Integer semanas = in.has("semanas") && in.get("semanas").isJsonPrimitive() ? in.get("semanas").getAsInt() : null;
        ctx.criado(ctx.servicos().reservas().reservarRecorrente(ctx.usuario(), base, semanas));
    }
}
