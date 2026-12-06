package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.LaboratorioDTO;
import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.service.excecao.AppException;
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
        LaboratorioEntradaDTO form = new LaboratorioEntradaDTO();
        Long editar = paramLong(req, "editar");
        if (editar != null) {
            try {
                LaboratorioDTO lab = servicos(req).laboratorios().buscar(usuario(req), editar);
                form.setCodigo(lab.getCodigo());
                form.setNome(lab.getNome());
                form.setCapacidade(lab.getCapacidade());
                form.setRecursos(lab.getRecursos());
                form.setAtivo(lab.isAtivo());
                req.setAttribute("editandoId", editar);
            } catch (AppException e) {
                mostrarErros(req, e);
            }
        }
        mostrar(req, resp, form);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        UsuarioLogadoDTO u = usuario(req);
        String acao = req.getParameter("acao");
        Long id = paramLong(req, "id");

        if ("ativar".equals(acao) || "desativar".equals(acao)) {
            try {
                LaboratorioDTO lab = servicos(req).laboratorios().alterarAtivo(u, id == null ? -1 : id, "ativar".equals(acao));
                Sessao.flash(req, lab.getCodigo() + (lab.isAtivo() ? " ativado." : " desativado."));
            } catch (AppException e) {
                Sessao.flashErro(req, e.getMessage());
            }
            redirecionar(req, resp, "/admin/laboratorios");
            return;
        }

        LaboratorioEntradaDTO form = new LaboratorioEntradaDTO();
        form.setCodigo(req.getParameter("codigo"));
        form.setNome(req.getParameter("nome"));
        form.setCapacidade(paramInt(req, "capacidade"));
        form.setRecursos(req.getParameter("recursos"));
        form.setAtivo(req.getParameter("ativo") != null);
        try {
            LaboratorioDTO salvo = id == null
                    ? servicos(req).laboratorios().criar(u, form)
                    : servicos(req).laboratorios().atualizar(u, id, form);
            Sessao.flash(req, "Laboratório " + salvo.getCodigo() + " salvo.");
            redirecionar(req, resp, "/admin/laboratorios");
        } catch (AppException e) {
            mostrarErros(req, e);
            if (id != null) req.setAttribute("editandoId", id);
            mostrar(req, resp, form);
        }
    }

    private void mostrar(HttpServletRequest req, HttpServletResponse resp, LaboratorioEntradaDTO form)
            throws ServletException, IOException {
        req.setAttribute("form", form);
        req.setAttribute("laboratorios", servicos(req).laboratorios().listar(usuario(req)));
        exibir(req, resp, "admin/laboratorios.jsp");
    }
}
