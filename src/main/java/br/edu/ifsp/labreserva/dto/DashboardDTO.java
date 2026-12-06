package br.edu.ifsp.labreserva.dto;

import java.util.List;
import java.util.Map;

/** D02: visão agregada do admin num único objeto (página e GET /api/dashboard). */
public class DashboardDTO {

    public static class OcupacaoLaboratorio {
        private final String codigo;
        private final String nome;
        private final int horasReservadas;
        private final double percentual;
        public OcupacaoLaboratorio(String codigo, String nome, int horasReservadas, double percentual) {
            this.codigo = codigo; this.nome = nome; this.horasReservadas = horasReservadas; this.percentual = percentual;
        }
        public String getCodigo() { return codigo; }
        public String getNome() { return nome; }
        public int getHorasReservadas() { return horasReservadas; }
        public double getPercentual() { return percentual; }
    }

    public static class UsoLaboratorio {
        private final String codigo;
        private final String nome;
        private final long totalReservas;
        public UsoLaboratorio(String codigo, String nome, long totalReservas) {
            this.codigo = codigo; this.nome = nome; this.totalReservas = totalReservas;
        }
        public String getCodigo() { return codigo; }
        public String getNome() { return nome; }
        public long getTotalReservas() { return totalReservas; }
    }

    public static class HorarioPico {
        private final String hora;
        private final long totalReservas;
        public HorarioPico(String hora, long totalReservas) { this.hora = hora; this.totalReservas = totalReservas; }
        public String getHora() { return hora; }
        public long getTotalReservas() { return totalReservas; }
    }

    private final String inicioSemana;
    private final String fimSemana;
    private final List<OcupacaoLaboratorio> ocupacaoSemana;
    private final Map<String, Long> reservasPorStatus;
    private final List<UsoLaboratorio> laboratoriosMaisUsados;
    private final HorarioPico horarioMaiorProcura;
    private final int usuariosOnline;

    public DashboardDTO(String inicioSemana, String fimSemana, List<OcupacaoLaboratorio> ocupacaoSemana,
                        Map<String, Long> reservasPorStatus, List<UsoLaboratorio> laboratoriosMaisUsados,
                        HorarioPico horarioMaiorProcura, int usuariosOnline) {
        this.inicioSemana = inicioSemana;
        this.fimSemana = fimSemana;
        this.ocupacaoSemana = ocupacaoSemana;
        this.reservasPorStatus = reservasPorStatus;
        this.laboratoriosMaisUsados = laboratoriosMaisUsados;
        this.horarioMaiorProcura = horarioMaiorProcura;
        this.usuariosOnline = usuariosOnline;
    }

    public String getInicioSemana() { return inicioSemana; }
    public String getFimSemana() { return fimSemana; }
    public List<OcupacaoLaboratorio> getOcupacaoSemana() { return ocupacaoSemana; }
    public Map<String, Long> getReservasPorStatus() { return reservasPorStatus; }
    public List<UsoLaboratorio> getLaboratoriosMaisUsados() { return laboratoriosMaisUsados; }
    public HorarioPico getHorarioMaiorProcura() { return horarioMaiorProcura; }
    public int getUsuariosOnline() { return usuariosOnline; }
}
