package br.edu.ifsp.labreserva.dto;

import java.util.List;

/** D03: saída de GET /api/publico/agenda. */
public class AgendaPublicaDTO {
    private final String laboratorio;
    private final String nomeLaboratorio;
    private final String inicioSemana;
    private final String fimSemana;
    private final List<FaixaOcupadaDTO> faixasOcupadas;

    public AgendaPublicaDTO(String laboratorio, String nomeLaboratorio, String inicioSemana,
                            String fimSemana, List<FaixaOcupadaDTO> faixasOcupadas) {
        this.laboratorio = laboratorio;
        this.nomeLaboratorio = nomeLaboratorio;
        this.inicioSemana = inicioSemana;
        this.fimSemana = fimSemana;
        this.faixasOcupadas = faixasOcupadas;
    }

    public String getLaboratorio() { return laboratorio; }
    public String getNomeLaboratorio() { return nomeLaboratorio; }
    public String getInicioSemana() { return inicioSemana; }
    public String getFimSemana() { return fimSemana; }
    public List<FaixaOcupadaDTO> getFaixasOcupadas() { return faixasOcupadas; }
}
