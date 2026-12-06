package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;

import java.time.Clock;

/** Monta os serviços uma única vez; o AppListener guarda esta instância no ServletContext. */
public class Servicos {

    public static final String ATRIBUTO_CONTEXTO = "servicos";

    private final AuthService auth;
    private final LaboratorioService laboratorios;
    private final ReservaService reservas;

    public Servicos(ConnectionFactory fabrica) {
        this.auth = new AuthService(fabrica);
        this.laboratorios = new LaboratorioService(fabrica);
        this.reservas = new ReservaService(fabrica, Clock.systemDefaultZone());
    }

    public AuthService auth() { return auth; }
    public LaboratorioService laboratorios() { return laboratorios; }
    public ReservaService reservas() { return reservas; }
}
