package br.edu.ifsp.labreserva.dto;

/**
 * Visão agregada do admin. Nesta etapa (contrato do DashboardService, L01)
 * tem só o período e os usuários on-line; os indicadores calculados no banco
 * entram com o requisito D02.
 */
public class DashboardDTO {

    private final String inicioSemana;
    private final String fimSemana;
    private final int usuariosOnline;

    public DashboardDTO(String inicioSemana, String fimSemana, int usuariosOnline) {
        this.inicioSemana = inicioSemana;
        this.fimSemana = fimSemana;
        this.usuariosOnline = usuariosOnline;
    }

    public String getInicioSemana() { return inicioSemana; }
    public String getFimSemana() { return fimSemana; }
    public int getUsuariosOnline() { return usuariosOnline; }
}
