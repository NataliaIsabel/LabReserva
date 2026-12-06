package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.MontadorDTO;
import br.edu.ifsp.labreserva.listener.SessaoListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Página /admin/dashboard (D02): o mesmo DTO servido em GET /api/dashboard. */
@WebServlet("/admin/dashboard")
public class DashboardServlet extends PaginaBase {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("dashboard", servicos(req).dashboard()
                .montar(usuario(req), MontadorDTO.data(req.getParameter("data")), SessaoListener.usuariosOnline()));
        exibir(req, resp, "admin/dashboard.jsp");
    }
}
