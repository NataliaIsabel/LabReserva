package br.edu.ifsp.labreserva.web.api;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.service.Servicos;
import br.edu.ifsp.labreserva.service.excecao.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.excecao.NaoEncontradoException;
import br.edu.ifsp.labreserva.web.Sessao;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Tudo que um Command precisa, sem que ele conheça o roteamento. */
public class ApiContexto {

    private final HttpServletRequest req;
    private final HttpServletResponse resp;
    private final Map<String, String> parametrosCaminho;

    public ApiContexto(HttpServletRequest req, HttpServletResponse resp, Map<String, String> parametrosCaminho) {
        this.req = req;
        this.resp = resp;
        this.parametrosCaminho = parametrosCaminho;
    }

    public HttpServletRequest req() { return req; }
    public Servicos servicos() { return Sessao.servicos(req); }
    public UsuarioLogadoDTO usuario() { return Sessao.usuario(req); }

    /** {id} do caminho. Texto não numérico = recurso inexistente (404). */
    public long idDoCaminho() {
        String v = parametrosCaminho.get("id");
        try {
            return Long.parseLong(v);
        } catch (NumberFormatException e) {
            throw new NaoEncontradoException("Recurso " + v + " não encontrado.");
        }
    }

    public String query(String nome) {
        String v = req.getParameter(nome);
        return v == null || v.isBlank() ? null : v.trim();
    }

    public Long queryLong(String nome) {
        String v = query(nome);
        if (v == null) return null;
        try {
            return Long.valueOf(v);
        } catch (NumberFormatException e) {
            throw new DadosInvalidosException("Parâmetro " + nome + " deve ser numérico.");
        }
    }

    public LocalDate queryData(String nome) {
        String v = query(nome);
        if (v == null) return null;
        try {
            return LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            throw new DadosInvalidosException("Parâmetro " + nome + " deve estar no formato AAAA-MM-DD.");
        }
    }

    /** Lê o corpo JSON para um DTO de entrada (D01: nunca para uma entidade). */
    public <T> T corpo(Class<T> tipo) throws IOException {
        T obj;
        try {
            obj = RespostaJson.GSON.fromJson(req.getReader(), tipo);
        } catch (JsonParseException e) {
            throw new DadosInvalidosException("JSON inválido no corpo da requisição.");
        }
        if (obj == null) throw new DadosInvalidosException("O corpo JSON é obrigatório.");
        return obj;
    }

    /** Corpo como objeto JSON genérico (login e campos extras como "semanas"). */
    public JsonObject corpoJson() throws IOException {
        JsonElement el;
        try {
            el = JsonParser.parseReader(req.getReader());
        } catch (JsonParseException e) {
            throw new DadosInvalidosException("JSON inválido no corpo da requisição.");
        }
        if (el == null || !el.isJsonObject()) throw new DadosInvalidosException("O corpo JSON é obrigatório.");
        return el.getAsJsonObject();
    }

    public void ok(Object corpo) throws IOException { RespostaJson.enviar(resp, 200, corpo); }
    public void criado(Object corpo) throws IOException { RespostaJson.enviar(resp, 201, corpo); }
    public void semConteudo() { resp.setStatus(204); }
}