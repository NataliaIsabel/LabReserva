package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.service.Servicos;
import br.edu.ifsp.labreserva.service.excecao.AppException;
import br.edu.ifsp.labreserva.service.excecao.DadosInvalidosException;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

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

    /** Coloca as mensagens de uma exceção da aplicação no request para a JSP. */
    protected void mostrarErros(HttpServletRequest req, AppException e) {
        List<String> erros = e instanceof DadosInvalidosException d ? d.getErros() : List.of(e.getMessage());
        req.setAttribute("erros", erros);
    }

    protected static Long paramLong(HttpServletRequest req, String nome) {
        String v = req.getParameter(nome);
        if (v == null || v.isBlank()) return null;
        try {
            return Long.valueOf(v.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected static Integer paramInt(HttpServletRequest req, String nome) {
        String v = req.getParameter(nome);
        if (v == null || v.isBlank()) return null;
        try {
            return Integer.valueOf(v.trim());
        } catch (NumberFormatException e) {
            return 0;   // vira mensagem do validator
        }
    }
}
