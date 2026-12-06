package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.service.excecao.AppException;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Página /minhas-reservas, com o botão cancelar (POST + PRG). */
@WebServlet("/minhas-reservas")
public class MinhasReservasServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Sessao.consumirFlash(req);
        req.setAttribute("reservas", servicos(req).reservas().minhasReservas(usuario(req)));
        exibir(req, resp, "minhas-reservas.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long id = paramLong(req, "id");
        try {
            servicos(req).reservas().cancelar(usuario(req), id == null ? -1 : id);
            Sessao.flash(req, "Reserva cancelada. A faixa foi liberada na agenda.");
        } catch (AppException e) {
            Sessao.flashErro(req, e.getMessage());
        }
        redirecionar(req, resp, "/minhas-reservas");
    }
}
