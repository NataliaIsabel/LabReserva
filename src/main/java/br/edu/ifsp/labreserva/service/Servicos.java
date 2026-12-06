package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;

import java.time.Clock;

/**
 * Monta os serviços uma única vez com a fábrica de conexões recebida.
 * Web: criado no AppListener com JndiConnectionFactory e guardado no ServletContext.
 * CLI: criado no ImportadorReservas com ConexaoLinhaDeComando.
 */
public class Servicos {

    public static final String ATRIBUTO_CONTEXTO = "servicos";

    private final AuthService auth;
    private final LaboratorioService laboratorios;
    private final ReservaService reservas;
    private final DashboardService dashboard;

    public Servicos(ConnectionFactory fabrica) {
        this(fabrica, Clock.systemDefaultZone());
    }

    public Servicos(ConnectionFactory fabrica, Clock relogio) {
        this.auth = new AuthServiceImpl(fabrica);
        this.laboratorios = new LaboratorioServiceImpl(fabrica);
        this.reservas = new ReservaServiceImpl(fabrica, relogio);
        this.dashboard = new DashboardServiceImpl(fabrica, relogio);
    }

    public AuthService auth() { return auth; }
    public LaboratorioService laboratorios() { return laboratorios; }
    public ReservaService reservas() { return reservas; }
    public DashboardService dashboard() { return dashboard; }
}
