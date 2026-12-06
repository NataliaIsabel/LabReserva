package br.edu.ifsp.labreserva.web;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.service.Servicos;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Acesso centralizado à sessão e aos serviços (usado por páginas, Commands e filtros). */
public final class Sessao {

    public static final String USUARIO = "usuarioLogado";
    private static final String FLASH = "flash";
    private static final String FLASH_ERRO = "flashErro";

    private Sessao() { }

    public static Servicos servicos(HttpServletRequest req) {
        return (Servicos) req.getServletContext().getAttribute(Servicos.ATRIBUTO_CONTEXTO);
    }

    /** Nunca cria sessão. */
    public static UsuarioLogadoDTO usuario(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (UsuarioLogadoDTO) s.getAttribute(USUARIO);
    }

    /**
     * S02/S03: cria a sessão, troca o identificador (proteção contra fixação de sessão)
     * e guarda só o DTO com id, nome e perfil.
     */
    public static void iniciar(HttpServletRequest req, UsuarioLogadoDTO usuario) {
        HttpSession sessao = req.getSession(true);
        req.changeSessionId();
        sessao.setAttribute(USUARIO, usuario);
    }

    /** S02: logout invalida a sessão. */
    public static void encerrar(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
    }

    /** W03 (PRG): mensagem guardada antes do redirect e exibida uma única vez. */
    public static void flash(HttpServletRequest req, String mensagem) {
        HttpSession s = req.getSession(false);
        if (s != null) s.setAttribute(FLASH, mensagem);
    }

    /** Erro de uma ação sem formulário (ex.: cancelar), também exibido uma única vez. */
    public static void flashErro(HttpServletRequest req, String mensagem) {
        HttpSession s = req.getSession(false);
        if (s != null) s.setAttribute(FLASH_ERRO, mensagem);
    }

    /** Move os flashes da sessão para o request e os apaga da sessão: aparecem uma vez só. */
    public static void consumirFlash(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return;
        if (s.getAttribute(FLASH) != null) {
            req.setAttribute("mensagem", s.getAttribute(FLASH));
            s.removeAttribute(FLASH);
        }
        if (s.getAttribute(FLASH_ERRO) != null) {
            req.setAttribute("erros", java.util.List.of(s.getAttribute(FLASH_ERRO)));
            s.removeAttribute(FLASH_ERRO);
        }
    }
}
