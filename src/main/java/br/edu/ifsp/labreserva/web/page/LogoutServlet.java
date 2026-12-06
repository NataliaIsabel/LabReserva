package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** S02: logout invalida a sessão. Usa ?saiu=1 em vez de flash para não criar sessão nova. */
@WebServlet("/logout")
public class LogoutServlet extends PaginaBase {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Sessao.encerrar(req);
        redirecionar(req, resp, "/login?saiu=1");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        doPost(req, resp);
    }
}
