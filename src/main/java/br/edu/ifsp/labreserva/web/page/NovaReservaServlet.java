package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.ReservaDTO;
import br.edu.ifsp.labreserva.dto.ReservaEntradaDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.service.excecao.AppException;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** Página /reservas/nova (W03: PRG). Professor e admin veem a opção de recorrência. */
@WebServlet("/reservas/nova")
public class NovaReservaServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Pré-preenchimento vindo de um clique na agenda: ?lab=1&data=2026-12-01&inicio=08:00
        ReservaEntradaDTO form = new ReservaEntradaDTO();
        form.setLaboratorioId(paramLong(req, "lab"));
        form.setData(req.getParameter("data"));
        form.setHoraInicio(req.getParameter("inicio"));
        form.setParticipantes(1);
        mostrarFormulario(req, resp, form, false);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioLogadoDTO u = usuario(req);
        ReservaEntradaDTO form = new ReservaEntradaDTO();
        form.setLaboratorioId(paramLong(req, "laboratorioId"));
        form.setData(req.getParameter("data"));
        form.setHoraInicio(req.getParameter("horaInicio"));
        form.setHoraFim(req.getParameter("horaFim"));
        form.setParticipantes(paramInt(req, "participantes"));
        form.setFinalidade(req.getParameter("finalidade"));
        boolean recorrente = req.getParameter("recorrente") != null;
        form.setSemanas(paramInt(req, "semanas"));

        try {
            if (recorrente) {
                List<ReservaDTO> criadas = servicos(req).reservas().reservarRecorrente(u, form);
                Sessao.flash(req, criadas.size() + " reservas semanais criadas com sucesso.");
            } else {
                ReservaDTO r = servicos(req).reservas().reservar(u, form);
                Sessao.flash(req, "PENDENTE".equals(r.getStatus())
                        ? "Pedido enviado! A reserva aguarda aprovação do administrador."
                        : "Reserva confirmada!");
            }
            redirecionar(req, resp, "/minhas-reservas");        // sucesso: redirect
        } catch (AppException e) {
            mostrarErros(req, e);                                // erro: forward com os campos
            mostrarFormulario(req, resp, form, recorrente);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, ReservaEntradaDTO form,
                                   boolean recorrente) throws ServletException, IOException {
        req.setAttribute("form", form);
        req.setAttribute("recorrente", recorrente);
        req.setAttribute("laboratorios", servicos(req).laboratorios().listarAtivos(usuario(req)));
        exibir(req, resp, "reserva-form.jsp");
    }
}
