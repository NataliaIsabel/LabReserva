package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.service.excecao.NaoEncontradoException;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/** Página /agenda: grade da semana de um laboratório, com navegação entre semanas. */
@WebServlet("/agenda")
public class AgendaServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Sessao.consumirFlash(req);
        UsuarioLogadoDTO u = usuario(req);
        Long labId = paramLong(req, "lab");

        Laboratorio lab;
        try {
            lab = servicos(req).laboratorios().buscarOuPrimeiroAtivo(labId);
        } catch (NaoEncontradoException e) {
            if (labId == null) throw e;
            lab = servicos(req).laboratorios().buscarOuPrimeiroAtivo(null); // id inválido: volta ao padrão
        }
        LocalDate referencia = paramData(req, "semana");
        LocalDate segunda = (referencia == null ? LocalDate.now() : referencia)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        req.setAttribute("agenda", new AgendaSemana(lab, segunda,
                servicos(req).reservas().agenda(lab.getId(), segunda, segunda.plusDays(4)), u));
        req.setAttribute("laboratorios", servicos(req).laboratorios().listarAtivos());
        exibir(req, resp, "agenda.jsp");
    }

}
