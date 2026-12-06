package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.service.Servicos;
import br.edu.ifsp.labreserva.service.excecao.*;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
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

    /** As exceções que viram mensagem para o usuário (as demais viram página 500). */
    protected static boolean erroDaAplicacao(RuntimeException e) {
        return e instanceof DadosInvalidosException || e instanceof RegraNegocioException
            || e instanceof ConflitoHorarioException || e instanceof NaoEncontradoException
            || e instanceof CredenciaisInvalidasException;
    }

    /** Coloca as mensagens de uma exceção da aplicação no request para a JSP. */
    protected void mostrarErros(HttpServletRequest req, RuntimeException e) {
        List<String> erros = e instanceof DadosInvalidosException d ? d.getErros() : List.of(e.getMessage());
        req.setAttribute("erros", erros);
    }

    /** Texto inválido vira null; o ReservaValidator transforma o null em mensagem. */
    protected static LocalDate paramData(HttpServletRequest req, String nome) {
        String v = req.getParameter(nome);
        if (v == null || v.isBlank()) return null;
        try {
            return LocalDate.parse(v.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    protected static LocalTime paramHora(HttpServletRequest req, String nome) {
        String v = req.getParameter(nome);
        if (v == null || v.isBlank()) return null;
        try {
            return LocalTime.parse(v.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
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
