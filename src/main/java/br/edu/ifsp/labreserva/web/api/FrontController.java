package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.service.excecao.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * W05: Front Controller. Um único servlet recebe /api/*, encontra o Command
 * pela combinação método + caminho e delega. Também é o ponto único de
 * tratamento de erros da API (W06): tudo vira {"erro": "..."}.
 */
@WebServlet("/api/*")
public class FrontController extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(FrontController.class.getName());
    private final ApiRotas rotas = new ApiRotas();

    /** Sobrescreve service() para atender também PATCH, que o HttpServlet não roteia. */
    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String metodo = req.getMethod();
        String[] caminho = ApiRotas.dividir(req.getPathInfo() == null ? "/" : req.getPathInfo());

        boolean caminhoExiste = false;
        for (ApiRotas.Rota rota : rotas.todas()) {
            Map<String, String> params = rota.casar(metodo, caminho);
            if (params != null) {
                executar(rota.command(), new ApiContexto(req, resp, params), resp);
                return;
            }
            caminhoExiste |= rotaComOutroMetodo(rota, caminho);
        }
        if (caminhoExiste) {
            RespostaJson.erro(resp, 405, "Método " + metodo + " não suportado neste endpoint.");
        } else {
            RespostaJson.erro(resp, 404, "Endpoint não encontrado: " + metodo + " " + req.getRequestURI());
        }
    }

    /** Exceção da aplicação -> status HTTP. */
    private int status(RuntimeException e) {
        if (e instanceof DadosInvalidosException) return 400;
        if (e instanceof CredenciaisInvalidasException) return 401;
        if (e instanceof NaoEncontradoException) return 404;
        if (e instanceof ConflitoHorarioException) return 409;
        return 422;   // RegraNegocioException
    }

    private boolean rotaComOutroMetodo(ApiRotas.Rota rota, String[] caminho) {
        return rota.mesmoCaminho(caminho);
    }

    private void executar(Command command, ApiContexto ctx, HttpServletResponse resp) throws IOException {
        try {
            command.executar(ctx);
        } catch (DadosInvalidosException | CredenciaisInvalidasException | NaoEncontradoException
                 | ConflitoHorarioException | RegraNegocioException e) {
            RespostaJson.erro(resp, status(e), e.getMessage());
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Erro inesperado na API", e);
            RespostaJson.erro(resp, 500, "Erro interno no servidor.");
        }
    }
}
