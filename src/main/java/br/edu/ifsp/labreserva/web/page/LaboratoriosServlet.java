package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Página /admin/laboratorios: cadastro, edição e ativação. */
@WebServlet("/admin/laboratorios")
public class LaboratoriosServlet extends PaginaBase {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Sessao.consumirFlash(req);
        Laboratorio form = new Laboratorio();
        Long editar = paramLong(req, "editar");
        if (editar != null) {
            try {
                form = servicos(req).laboratorios().buscar(usuario(req), editar);
                req.setAttribute("editandoId", editar);
            } catch (RuntimeException e) {
                if (!erroDaAplicacao(e)) throw e;
                mostrarErros(req, e);
            }
        }
        mostrar(req, resp, form);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String acao = req.getParameter("acao");
        Long id = paramLong(req, "id");

        if ("ativar".equals(acao) || "desativar".equals(acao)) {
            try {
                Laboratorio lab = servicos(req).laboratorios().alterarAtivo(usuario(req), id == null ? -1 : id, "ativar".equals(acao));
                Sessao.flash(req, lab.getCodigo() + (lab.isAtivo() ? " ativado." : " desativado."));
            } catch (RuntimeException e) {
                if (!erroDaAplicacao(e)) throw e;
                Sessao.flashErro(req, e.getMessage());
            }
            redirecionar(req, resp, "/admin/laboratorios");
            return;
        }

        Laboratorio form = new Laboratorio();
        form.setId(id);
        form.setCodigo(req.getParameter("codigo"));
        form.setNome(req.getParameter("nome"));
        Integer capacidade = paramInt(req, "capacidade");
        form.setCapacidade(capacidade == null ? 0 : capacidade);
        form.setRecursos(req.getParameter("recursos"));
        form.setAtivo(req.getParameter("ativo") != null);
        try {
            Laboratorio salvo = id == null
                    ? servicos(req).laboratorios().criar(usuario(req), form)
                    : servicos(req).laboratorios().atualizar(usuario(req), form);
            Sessao.flash(req, "Laboratório " + salvo.getCodigo() + " salvo.");
            redirecionar(req, resp, "/admin/laboratorios");
        } catch (RuntimeException e) {
            if (!erroDaAplicacao(e)) throw e;
            mostrarErros(req, e);
            if (id != null) req.setAttribute("editandoId", id);
            mostrar(req, resp, form);
        }
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse resp, Laboratorio form)
            throws ServletException, IOException {
        req.setAttribute("form", form);
        req.setAttribute("laboratorios", servicos(req).laboratorios().listar(usuario(req)));
        exibir(req, resp, "admin/laboratorios.jsp");
    }
}
