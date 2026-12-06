package br.edu.ifsp.labreserva.web.page;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** "/" leva para a agenda (ou para o login, via FiltroAutenticacao). */
@WebServlet("")
public class RaizServlet extends PaginaBase {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        redirecionar(req, resp, "/agenda");
    }
}
