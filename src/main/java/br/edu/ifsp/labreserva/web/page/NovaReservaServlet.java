package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.service.excecao.AppException;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Página /reservas/nova (W03: PRG). Professor e admin veem a opção de recorrência.
 * Erro: forward para o formulário (a JSP reexibe os campos com ${param.x}).
 * Sucesso: redirect com mensagem flash.
 */
@WebServlet("/reservas/nova")
public class NovaReservaServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        mostrarFormulario(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioLogadoDTO u = usuario(req);
        Reserva r = new Reserva();
        r.setLaboratorioId(paramLong(req, "laboratorioId"));
        r.setData(paramData(req, "data"));
        r.setHoraInicio(paramHora(req, "horaInicio"));
        r.setHoraFim(paramHora(req, "horaFim"));
        Integer participantes = paramInt(req, "participantes");
        r.setParticipantes(participantes == null ? 0 : participantes);
        r.setFinalidade(req.getParameter("finalidade") == null ? null : req.getParameter("finalidade").trim());

        try {
            if (req.getParameter("recorrente") != null) {
                List<Reserva> criadas = servicos(req).reservas().reservarRecorrente(u, r, paramInt(req, "semanas"));
                Sessao.flash(req, criadas.size() + " reservas semanais criadas com sucesso.");
            } else {
                Reserva criada = servicos(req).reservas().reservar(u, r);
                Sessao.flash(req, criada.getStatus() == StatusReserva.PENDENTE
                        ? "Pedido enviado! A reserva aguarda aprovação do administrador."
                        : "Reserva confirmada!");
            }
            redirecionar(req, resp, "/minhas-reservas");
        } catch (AppException e) {
            mostrarErros(req, e);
            mostrarFormulario(req, resp);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("laboratorios", servicos(req).laboratorios().listarAtivos(usuario(req)));
        exibir(req, resp, "reserva-form.jsp");
    }
}
