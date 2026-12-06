package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.AgendaSemanaDTO;
import br.edu.ifsp.labreserva.dto.MontadorDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.service.excecao.NaoEncontradoException;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Página /agenda: grade da semana (S05: reabre no último laboratório consultado,
 * guardado em cookie).
 */
@WebServlet("/agenda")
public class AgendaServlet extends PaginaBase {

    static final String COOKIE_LAB = "ultimoLab";
    private static final int NOVENTA_DIAS = 90 * 24 * 60 * 60;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Sessao.consumirFlash(req);
        UsuarioLogadoDTO u = usuario(req);
        Long labId = paramLong(req, "lab");
        if (labId == null) labId = labDoCookie(req);

        AgendaSemanaDTO agenda;
        try {
            agenda = servicos(req).reservas().agenda(u, labId, MontadorDTO.data(req.getParameter("semana")));
        } catch (NaoEncontradoException e) {
            if (labId == null) throw e;              // nenhum laboratório cadastrado
            agenda = servicos(req).reservas().agenda(u, null, null); // cookie velho: volta ao padrão
        }

        Cookie c = new Cookie(COOKIE_LAB, String.valueOf(agenda.getLaboratorio().getId()));
        c.setHttpOnly(true);
        c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        c.setMaxAge(NOVENTA_DIAS);
        resp.addCookie(c);

        req.setAttribute("agenda", agenda);
        req.setAttribute("laboratorios", servicos(req).laboratorios().listarAtivos(u));
        exibir(req, resp, "agenda.jsp");
    }

    private Long labDoCookie(HttpServletRequest req) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) {
            if (COOKIE_LAB.equals(c.getName())) {
                try {
                    return Long.valueOf(c.getValue());
                } catch (NumberFormatException e) {
                    return null;
                }
            }
        }
        return null;
    }
}
