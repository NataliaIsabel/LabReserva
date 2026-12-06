package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.service.excecao.CredenciaisInvalidasException;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Página /login (S01, S02, S04). */
@WebServlet("/login")
public class LoginServlet extends PaginaBase {

    static final String COOKIE_EMAIL = "lembrarEmail";
    private static final int TRINTA_DIAS = 30 * 24 * 60 * 60;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (usuario(req) != null) {
            redirecionar(req, resp, "/agenda");
            return;
        }
        String lembrado = lerCookie(req);
        if (lembrado != null) {             // S04: preenche o campo na próxima visita
            req.setAttribute("email", lembrado);
            req.setAttribute("lembrar", true);
        }
        if (req.getParameter("saiu") != null) req.setAttribute("mensagem", "Você saiu do sistema.");
        exibir(req, resp, "login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String senha = req.getParameter("senha");
        boolean lembrar = req.getParameter("lembrar") != null;
        try {
            UsuarioLogadoDTO u = servicos(req).auth().autenticar(email, senha);
            Sessao.iniciar(req, u);                        // S02: novo id de sessão
            gravarCookie(req, resp, lembrar ? email.trim() : null);
            Sessao.flash(req, "Olá, " + u.getNome() + "!");
            redirecionar(req, resp, "/agenda");            // W03: sucesso -> redirect
        } catch (CredenciaisInvalidasException e) {
            req.setAttribute("erros", java.util.List.of(e.getMessage()));
            req.setAttribute("email", email);              // W03: erro -> forward com campo preenchido
            req.setAttribute("lembrar", lembrar);
            exibir(req, resp, "login.jsp");
        }
    }

    /** S04: só o e-mail, 30 dias, HttpOnly. Desmarcar o checkbox apaga o cookie. */
    private void gravarCookie(HttpServletRequest req, HttpServletResponse resp, String email) {
        Cookie c = new Cookie(COOKIE_EMAIL, email == null ? "" : URLEncoder.encode(email, StandardCharsets.UTF_8));
        c.setHttpOnly(true);
        c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        c.setMaxAge(email == null ? 0 : TRINTA_DIAS);
        resp.addCookie(c);
    }

    private String lerCookie(HttpServletRequest req) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) {
            if (COOKIE_EMAIL.equals(c.getName()) && !c.getValue().isBlank()) {
                return URLDecoder.decode(c.getValue(), StandardCharsets.UTF_8);
            }
        }
        return null;
    }
}
