package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.ErroDTO;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Escrita de JSON compartilhada pelo FrontController e pelos filtros. */
public final class RespostaJson {

    public static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private RespostaJson() { }

    public static void enviar(HttpServletResponse resp, int status, Object corpo) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(GSON.toJson(corpo));
    }

    /** W06: todo erro da API sai como {"erro": "..."} */
    public static void erro(HttpServletResponse resp, int status, String mensagem) throws IOException {
        enviar(resp, status, new ErroDTO(mensagem));
    }
}
