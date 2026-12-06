package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioLogadoDTO;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Grade da página /agenda já montada (dias × horas), para que a JSP só
 * percorra listas com c:forEach. Na entrega final esta montagem vai para
 * dto.MontadorDTO / dto.AgendaSemanaDTO (D04).
 */
public class AgendaSemana {

    private static final DateTimeFormatter ROTULO_DIA = DateTimeFormatter.ofPattern("EEE dd/MM", Locale.forLanguageTag("pt-BR"));

    public static class Dia {
        private final String data;
        private final String rotulo;
        Dia(String data, String rotulo) { this.data = data; this.rotulo = rotulo; }
        public String getData() { return data; }
        public String getRotulo() { return rotulo; }
    }

    public static class Celula {
        private final String estado;
        private final String texto;
        private final boolean minha;
        Celula(String estado, String texto, boolean minha) { this.estado = estado; this.texto = texto; this.minha = minha; }
        public String getEstado() { return estado; }
        public String getTexto() { return texto; }
        public boolean isMinha() { return minha; }
    }

    public static class Linha {
        private final String hora;
        private final List<Celula> celulas;
        Linha(String hora, List<Celula> celulas) { this.hora = hora; this.celulas = celulas; }
        public String getHora() { return hora; }
        public List<Celula> getCelulas() { return celulas; }
    }

    private final Laboratorio laboratorio;
    private final LocalDate segunda;
    private final List<Dia> dias = new ArrayList<>();
    private final List<Linha> linhas = new ArrayList<>();

    public AgendaSemana(Laboratorio laboratorio, LocalDate segunda, List<Reserva> reservas, UsuarioLogadoDTO usuario) {
        this.laboratorio = laboratorio;
        this.segunda = segunda;
        for (int d = 0; d < 5; d++) {
            LocalDate dia = segunda.plusDays(d);
            dias.add(new Dia(dia.toString(), dia.format(ROTULO_DIA)));
        }
        for (int h = 7; h < 23; h++) {
            LocalTime hora = LocalTime.of(h, 0);
            List<Celula> celulas = new ArrayList<>();
            for (int d = 0; d < 5; d++) {
                LocalDate dia = segunda.plusDays(d);
                Reserva ocupante = null;
                for (Reserva r : reservas) {
                    if (r.getData().equals(dia) && !hora.isBefore(r.getHoraInicio()) && hora.isBefore(r.getHoraFim())) {
                        ocupante = r;
                        break;
                    }
                }
                if (ocupante == null) {
                    celulas.add(new Celula("LIVRE", "", false));
                } else {
                    boolean minha = ocupante.getUsuarioId() == usuario.getId();
                    String quem = minha ? "Sua reserva" : (usuario.isAdmin() ? ocupante.getUsuarioNome() : "Ocupado");
                    String status = ocupante.getStatus() == StatusReserva.PENDENTE ? "pendente" : "confirmada";
                    celulas.add(new Celula(ocupante.getStatus().name(), quem + " (" + status + ")", minha));
                }
            }
            linhas.add(new Linha(String.format("%02d:00", h), celulas));
        }
    }

    public Laboratorio getLaboratorio() { return laboratorio; }
    public String getInicioSemana() { return segunda.toString(); }
    public String getFimSemana() { return segunda.plusDays(4).toString(); }
    public String getSemanaAnterior() { return segunda.minusWeeks(1).toString(); }
    public String getProximaSemana() { return segunda.plusWeeks(1).toString(); }
    public List<Dia> getDias() { return dias; }
    public List<Linha> getLinhas() { return linhas; }
}
