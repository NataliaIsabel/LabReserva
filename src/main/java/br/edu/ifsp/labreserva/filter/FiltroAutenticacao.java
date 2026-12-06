package br.edu.ifsp.labreserva.filter;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.web.Sessao;
import br.edu.ifsp.labreserva.web.api.RespostaJson;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * F02: sem usuário na sessão, páginas redirecionam para /login e a API responde 401 JSON.
 * Usa getSession(false): o filtro NUNCA cria sessão.
 */
public class FiltroAutenticacao extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        String caminho = caminho(req);
        UsuarioLogadoDTO usuario = Sessao.usuario(req);

        if (usuario != null) {
            req.setAttribute(Sessao.USUARIO, usuario);   // as JSPs (session="false") leem daqui
            chain.doFilter(req, res);
            return;
        }
        if (liberado(caminho)) {
            chain.doFilter(req, res);
            return;
        }
        if (caminho.startsWith("/api/")) {
            RespostaJson.erro(res, HttpServletResponse.SC_UNAUTHORIZED, "Não autenticado. Faça login em /api/auth/login.");
        } else {
            res.sendRedirect(req.getContextPath() + "/login");
        }
    }

    private boolean liberado(String caminho) {
        return caminho.equals("/login")
            || caminho.equals("/api/auth/login")
            || caminho.startsWith("/api/publico/")
            || caminho.startsWith("/css/")
            || caminho.equals("/favicon.ico");
    }

    static String caminho(HttpServletRequest req) {
        return req.getRequestURI().substring(req.getContextPath().length());
    }
}
