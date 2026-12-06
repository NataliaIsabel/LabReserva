package br.edu.ifsp.labreserva.dto;

/** Saída: reserva (lista de "minhas reservas", pendentes e API autenticada). */
public class ReservaDTO {
    private Long id;
    private Long laboratorioId;
    private String laboratorioCodigo;
    private String laboratorioNome;
    private Long usuarioId;
    private String usuarioNome;
    private String data;
    /** Mesma data em dd/MM/aaaa, para as telas. */
    private String dataExibicao;
    private String horaInicio;
    private String horaFim;
    private int participantes;
    private String finalidade;
    private String status;
    private String criadaEm;
    private String grupoRecorrencia;
    /** Calculado para quem está consultando: o botão "cancelar" aparece? */
    private boolean cancelavel;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getLaboratorioId() { return laboratorioId; }
    public void setLaboratorioId(Long laboratorioId) { this.laboratorioId = laboratorioId; }
    public String getLaboratorioCodigo() { return laboratorioCodigo; }
    public void setLaboratorioCodigo(String laboratorioCodigo) { this.laboratorioCodigo = laboratorioCodigo; }
    public String getLaboratorioNome() { return laboratorioNome; }
    public void setLaboratorioNome(String laboratorioNome) { this.laboratorioNome = laboratorioNome; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public String getUsuarioNome() { return usuarioNome; }
    public void setUsuarioNome(String usuarioNome) { this.usuarioNome = usuarioNome; }
    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
    public String getDataExibicao() { return dataExibicao; }
    public void setDataExibicao(String dataExibicao) { this.dataExibicao = dataExibicao; }
    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }
    public String getHoraFim() { return horaFim; }
    public void setHoraFim(String horaFim) { this.horaFim = horaFim; }
    public int getParticipantes() { return participantes; }
    public void setParticipantes(int participantes) { this.participantes = participantes; }
    public String getFinalidade() { return finalidade; }
    public void setFinalidade(String finalidade) { this.finalidade = finalidade; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCriadaEm() { return criadaEm; }
    public void setCriadaEm(String criadaEm) { this.criadaEm = criadaEm; }
    public String getGrupoRecorrencia() { return grupoRecorrencia; }
    public void setGrupoRecorrencia(String grupoRecorrencia) { this.grupoRecorrencia = grupoRecorrencia; }
    public boolean isCancelavel() { return cancelavel; }
    public void setCancelavel(boolean cancelavel) { this.cancelavel = cancelavel; }
}
