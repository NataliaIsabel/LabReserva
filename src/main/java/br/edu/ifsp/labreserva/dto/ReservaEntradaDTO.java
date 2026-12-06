package br.edu.ifsp.labreserva.dto;

/**
 * Entrada: pedido de reserva, igual para web, API e importador.
 * Datas e horas chegam como texto ("2026-12-01", "08:00"); o serviço converte
 * e transforma texto inválido em mensagem de validação (400).
 */
public class ReservaEntradaDTO {
    private Long laboratorioId;
    private String data;
    private String horaInicio;
    private String horaFim;
    private Integer participantes;
    private String finalidade;
    /** Só para reserva recorrente: quantidade de semanas (2 a 8). */
    private Integer semanas;

    public Long getLaboratorioId() { return laboratorioId; }
    public void setLaboratorioId(Long laboratorioId) { this.laboratorioId = laboratorioId; }
    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }
    public String getHoraFim() { return horaFim; }
    public void setHoraFim(String horaFim) { this.horaFim = horaFim; }
    public Integer getParticipantes() { return participantes; }
    public void setParticipantes(Integer participantes) { this.participantes = participantes; }
    public String getFinalidade() { return finalidade; }
    public void setFinalidade(String finalidade) { this.finalidade = finalidade; }
    public Integer getSemanas() { return semanas; }
    public void setSemanas(Integer semanas) { this.semanas = semanas; }
}
