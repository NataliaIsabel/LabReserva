package br.edu.ifsp.labreserva.dto;

/** D03: uma faixa ocupada na agenda pública. Sem nome, e-mail ou finalidade. */
public class FaixaOcupadaDTO {
    private final String data;
    private final String horaInicio;
    private final String horaFim;

    public FaixaOcupadaDTO(String data, String horaInicio, String horaFim) {
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    public String getData() { return data; }
    public String getHoraInicio() { return horaInicio; }
    public String getHoraFim() { return horaFim; }
}
