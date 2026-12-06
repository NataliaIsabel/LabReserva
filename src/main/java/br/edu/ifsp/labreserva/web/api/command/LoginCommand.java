package br.edu.ifsp.labreserva.web.api.command;

import br.edu.ifsp.labreserva.dto.LoginDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.web.Sessao;
import br.edu.ifsp.labreserva.web.api.ApiContexto;
import br.edu.ifsp.labreserva.web.api.Command;

/** POST /api/auth/login -> 200 (UsuarioLogadoDTO) | 401 */
public class LoginCommand implements Command {
    @Override
    public void executar(ApiContexto ctx) throws Exception {
        LoginDTO in = ctx.corpo(LoginDTO.class);
        UsuarioLogadoDTO usuario = ctx.servicos().auth().autenticar(in.getEmail(), in.getSenha());
        Sessao.iniciar(ctx.req(), usuario);   // mesma regra da página: troca o id da sessão
        ctx.ok(usuario);
    }
}
