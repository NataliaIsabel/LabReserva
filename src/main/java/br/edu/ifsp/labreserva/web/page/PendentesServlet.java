package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.service.excecao.AppException;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Página /admin/pendentes: aprovar ou recusar (POST + PRG). */
@WebServlet("/admin/pendentes")
public class PendentesServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Sessao.consumirFlash(req);
        req.setAttribute("reservas", servicos(req).reservas().pendentes(usuario(req)));
        exibir(req, resp, "admin/pendentes.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = paramLong(req, "id");
        long reservaId = id == null ? -1 : id;
        try {
            if ("aprovar".equals(req.getParameter("acao"))) {
                servicos(req).reservas().aprovar(usuario(req), reservaId);
                Sessao.flash(req, "Reserva " + reservaId + " aprovada.");
            } else {
                servicos(req).reservas().recusar(usuario(req), reservaId);
                Sessao.flash(req, "Reserva " + reservaId + " recusada.");
            }
        } catch (AppException e) {
            Sessao.flashErro(req, e.getMessage());
        }
        redirecionar(req, resp, "/admin/pendentes");
    }
}
