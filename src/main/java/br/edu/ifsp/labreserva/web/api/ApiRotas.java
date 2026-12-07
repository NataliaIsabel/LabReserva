package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.web.api.command.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * W05: REGISTRO dos Commands. Para criar um endpoint novo basta acrescentar uma
 * linha aqui; o FrontController (roteamento) não muda.
 */
public final class ApiRotas {

    public record Rota(String metodo, String[] segmentos, Command command) {
        /** Devolve os parâmetros {x} se o caminho casar, ou null. */
        Map<String, String> casar(String metodo, String[] caminho) {
            if (!this.metodo.equals(metodo) || caminho.length != segmentos.length) return null;
            Map<String, String> params = new HashMap<>();
            for (int i = 0; i < segmentos.length; i++) {
                String s = segmentos[i];
                if (s.startsWith("{") && s.endsWith("}")) params.put(s.substring(1, s.length() - 1), caminho[i]);
                else if (!s.equals(caminho[i])) return null;
            }
            return params;
        }

        boolean mesmoCaminho(String[] caminho) {
            return casar(metodo, caminho) != null;
        }
    }

    private final List<Rota> rotas = new ArrayList<>();

    public ApiRotas() {
        // ---- autenticação
        registrar("POST",   "/auth/login",               new LoginCommand());
        registrar("POST",   "/auth/logout",              new LogoutCommand());
        registrar("GET",    "/auth/me",                  new MeCommand());
        // ---- laboratórios
        registrar("GET",    "/laboratorios",             new ListarLaboratoriosCommand());
        registrar("POST",   "/laboratorios",             new CriarLaboratorioCommand());
        registrar("PUT",    "/laboratorios/{id}",        new AtualizarLaboratorioCommand());
        // ---- reservas
        registrar("GET",    "/reservas",                 new ListarReservasCommand());
        registrar("POST",   "/reservas",                 new CriarReservaCommand());
        registrar("POST",   "/reservas/recorrentes",     new CriarReservaRecorrenteCommand());
        registrar("DELETE", "/reservas/{id}",            new CancelarReservaCommand());
        registrar("PATCH",  "/reservas/{id}/aprovar",    new AprovarReservaCommand());
        registrar("PATCH",  "/reservas/{id}/recusar",    new RecusarReservaCommand());
        // ---- admin e público
        registrar("GET",    "/dashboard",                new DashboardCommand());
        registrar("GET",    "/publico/agenda",           new AgendaPublicaCommand());
    }

    private void registrar(String metodo, String caminho, Command command) {
        rotas.add(new Rota(metodo, dividir(caminho), command));
    }

    public List<Rota> todas() {
        return rotas;
    }

    static String[] dividir(String caminho) {
        String limpo = caminho.replaceAll("^/+|/+$", "");
        return limpo.isEmpty() ? new String[0] : limpo.split("/");
    }
}
