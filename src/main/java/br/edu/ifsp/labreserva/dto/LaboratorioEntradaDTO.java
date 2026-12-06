package br.edu.ifsp.labreserva.dto;

/** Entrada: cadastro/edição de laboratório (formulário web e POST/PUT da API). */
public class LaboratorioEntradaDTO {
    private String codigo;
    private String nome;
    private Integer capacidade;
    private String recursos;
    private Boolean ativo;

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Integer getCapacidade() { return capacidade; }
    public void setCapacidade(Integer capacidade) { this.capacidade = capacidade; }
    public String getRecursos() { return recursos; }
    public void setRecursos(String recursos) { this.recursos = recursos; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
}
