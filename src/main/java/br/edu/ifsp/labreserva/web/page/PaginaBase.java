package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.service.Servicos;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Utilidades comuns aos Page Controllers (W04). Nenhuma regra de negócio aqui. */
public abstract class PaginaBase extends HttpServlet {

    protected Servicos servicos(HttpServletRequest req) {
        return Sessao.servicos(req);
    }

    protected UsuarioLogadoDTO usuario(HttpServletRequest req) {
        return Sessao.usuario(req);
    }

    /** Forward para uma JSP protegida em WEB-INF/jsp (W01). */
    protected void exibir(HttpServletRequest req, HttpServletResponse resp, String jsp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/" + jsp).forward(req, resp);
    }

    /** PRG: sucesso responde com redirect. */
    protected void redirecionar(HttpServletRequest req, HttpServletResponse resp, String caminho) throws IOException {
        resp.sendRedirect(req.getContextPath() + caminho);
    }

}
