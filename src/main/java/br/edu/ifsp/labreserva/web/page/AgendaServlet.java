package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.service.excecao.NaoEncontradoException;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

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

        Laboratorio lab;
        try {
            lab = servicos(req).laboratorios().buscarOuPrimeiroAtivo(u, labId);
        } catch (NaoEncontradoException e) {
            if (labId == null) throw e;
            lab = servicos(req).laboratorios().buscarOuPrimeiroAtivo(u, null); // cookie velho: volta ao padrão
        }
        LocalDate referencia = paramData(req, "semana");
        LocalDate segunda = (referencia == null ? LocalDate.now() : referencia)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        Cookie c = new Cookie(COOKIE_LAB, String.valueOf(lab.getId()));
        c.setHttpOnly(true);
        c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        c.setMaxAge(NOVENTA_DIAS);
        resp.addCookie(c);

        req.setAttribute("agenda", new AgendaSemana(lab, segunda,
                servicos(req).reservas().agenda(u, lab.getId(), segunda, segunda.plusDays(4)), u));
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
