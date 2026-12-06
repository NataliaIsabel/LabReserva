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
import java.util.regex.Pattern;

/**
 * F03: /admin/* e rotas administrativas da API exigem ADMIN (403).
 * Os serviços repetem a checagem (defesa em profundidade), porque o
 * importador de linha de comando não passa por filtros.
 */
public class FiltroAutorizacao extends HttpFilter {

    private static final Pattern APROVAR_RECUSAR = Pattern.compile("^/api/reservas/[^/]+/(aprovar|recusar)$");

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        String caminho = FiltroAutenticacao.caminho(req);
        if (!exigeAdmin(req.getMethod(), caminho)) {
            chain.doFilter(req, res);
            return;
        }
        UsuarioLogadoDTO u = Sessao.usuario(req);
        if (u != null && u.isAdmin()) {
            chain.doFilter(req, res);
        } else if (caminho.startsWith("/api/")) {
            RespostaJson.erro(res, HttpServletResponse.SC_FORBIDDEN, "Acesso permitido apenas ao administrador.");
        } else {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);  // página 403 do web.xml
        }
    }

    static boolean exigeAdmin(String metodo, String caminho) {
        if (caminho.startsWith("/admin/") || caminho.equals("/admin")) return true;
        if (caminho.equals("/api/dashboard")) return true;
        if (caminho.startsWith("/api/laboratorios") && (metodo.equals("POST") || metodo.equals("PUT"))) return true;
        return metodo.equals("PATCH") && APROVAR_RECUSAR.matcher(caminho).matches();
    }
}
