package br.edu.ifsp.labreserva.dto;

import java.util.List;

/**
 * Grade da página /agenda já montada (dias × horas), para que a JSP só percorra
 * listas com c:forEach, sem lógica.
 */
public class AgendaSemanaDTO {

    public static class Dia {
        private final String data;
        private final String rotulo;
        public Dia(String data, String rotulo) { this.data = data; this.rotulo = rotulo; }
        public String getData() { return data; }
        public String getRotulo() { return rotulo; }
    }

    public static class Celula {
        /** LIVRE, PENDENTE ou CONFIRMADA (vira classe CSS). */
        private final String estado;
        private final String texto;
        private final boolean minha;
        public Celula(String estado, String texto, boolean minha) { this.estado = estado; this.texto = texto; this.minha = minha; }
        public String getEstado() { return estado; }
        public String getTexto() { return texto; }
        public boolean isMinha() { return minha; }
    }

    public static class Linha {
        private final String hora;
        private final List<Celula> celulas;
        public Linha(String hora, List<Celula> celulas) { this.hora = hora; this.celulas = celulas; }
        public String getHora() { return hora; }
        public List<Celula> getCelulas() { return celulas; }
    }

    private final LaboratorioDTO laboratorio;
    private final String inicioSemana;
    private final String fimSemana;
    private final String semanaAnterior;
    private final String proximaSemana;
    private final List<Dia> dias;
    private final List<Linha> linhas;

    public AgendaSemanaDTO(LaboratorioDTO laboratorio, String inicioSemana, String fimSemana,
                           String semanaAnterior, String proximaSemana, List<Dia> dias, List<Linha> linhas) {
        this.laboratorio = laboratorio;
        this.inicioSemana = inicioSemana;
        this.fimSemana = fimSemana;
        this.semanaAnterior = semanaAnterior;
        this.proximaSemana = proximaSemana;
        this.dias = dias;
        this.linhas = linhas;
    }

    public LaboratorioDTO getLaboratorio() { return laboratorio; }
    public String getInicioSemana() { return inicioSemana; }
    public String getFimSemana() { return fimSemana; }
    public String getSemanaAnterior() { return semanaAnterior; }
    public String getProximaSemana() { return proximaSemana; }
    public List<Dia> getDias() { return dias; }
    public List<Linha> getLinhas() { return linhas; }
}
