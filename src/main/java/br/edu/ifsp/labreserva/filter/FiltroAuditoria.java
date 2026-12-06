package br.edu.ifsp.labreserva.filter;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * F04: uma linha no console por requisição: data/hora, usuário, método, URI,
 * status e duração. Fica ANTES da autenticação para medir o tempo total e
 * registrar também as respostas 401/403 geradas pelos filtros seguintes.
 */
public class FiltroAuditoria extends HttpFilter {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        long inicio = System.nanoTime();
        try {
            chain.doFilter(req, res);
        } finally {
            long ms = (System.nanoTime() - inicio) / 1_000_000;
            // lido DEPOIS da cadeia: assim o login aparece já com o usuário e o logout ainda com ele
            UsuarioLogadoDTO u = Sessao.usuario(req);
            Object antes = req.getAttribute(Sessao.USUARIO);
            String quem = u != null ? u.getNome() + " (" + u.getPerfil() + ")"
                        : antes instanceof UsuarioLogadoDTO a ? a.getNome() + " (" + a.getPerfil() + ")"
                        : "anônimo";
            String uri = req.getRequestURI() + (req.getQueryString() != null ? "?" + req.getQueryString() : "");
            System.out.printf("[AUDITORIA] %s | %s | %s %s | %d | %d ms%n",
                    LocalDateTime.now().format(FMT), quem, req.getMethod(), uri, res.getStatus(), ms);
        }
    }
}
