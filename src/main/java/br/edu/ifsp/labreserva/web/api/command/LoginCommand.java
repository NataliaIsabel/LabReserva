package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.web.Sessao;
import com.google.gson.JsonObject;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** POST /api/auth/login -> 200 (UsuarioLogadoDTO) | 401 */
public class LoginCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        JsonObject in = ctx.corpoJson();
        String email = in.has("email") && !in.get("email").isJsonNull() ? in.get("email").getAsString() : null;
        String senha = in.has("senha") && !in.get("senha").isJsonNull() ? in.get("senha").getAsString() : null;
        UsuarioLogadoDTO usuario = ctx.servicos().auth().autenticar(email, senha);
        Sessao.iniciar(ctx.req(), usuario);   // mesma regra da página: troca o id da sessão
        ctx.ok(usuario);
    }
}
