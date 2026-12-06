package br.edu.ifsp.labreserva.web.api;

import com.google.gson.*;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Escrita de JSON compartilhada pelo FrontController e pelos filtros.
 * Na entrega parcial a API ainda lê/escreve entidades, então o Gson precisa
 * saber converter LocalDate/LocalTime. Na final (tema D) tudo passa por DTOs.
 */
public final class RespostaJson {

    public static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .registerTypeAdapter(LocalDate.class, adaptador(LocalDate::parse))
            .registerTypeAdapter(LocalTime.class, adaptador(LocalTime::parse))
            .registerTypeAdapter(LocalDateTime.class, adaptador(LocalDateTime::parse))
            .create();

    private RespostaJson() { }

    public static void enviar(HttpServletResponse resp, int status, Object corpo) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(GSON.toJson(corpo));
    }

    /** W06: todo erro da API sai como {"erro": "..."} */
    public static void erro(HttpServletResponse resp, int status, String mensagem) throws IOException {
        enviar(resp, status, Map.of("erro", mensagem));
    }

    private interface Conversor<T> { T converter(String texto); }

    /** Texto inválido vira null; o Validator transforma o null em mensagem (400). */
    private static <T> TypeAdapter<T> adaptador(Conversor<T> conversor) {
        return new TypeAdapter<T>() {
            @Override
            public void write(com.google.gson.stream.JsonWriter out, T valor) throws IOException {
                if (valor == null) out.nullValue();
                else out.value(valor.toString().length() == 8 && valor instanceof LocalTime
                        ? valor.toString().substring(0, 5) : valor.toString());
            }

            @Override
            public T read(com.google.gson.stream.JsonReader in) throws IOException {
                if (in.peek() == com.google.gson.stream.JsonToken.NULL) { in.nextNull(); return null; }
                String texto = in.nextString();
                try {
                    return conversor.converter(texto.trim());
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        };
    }
}
