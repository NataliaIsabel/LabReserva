package br.edu.ifsp.labreserva.listener;

import br.edu.ifsp.labreserva.dao.ConexaoDireta;
import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.service.Servicos;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.time.LocalDateTime;
import java.util.logging.Logger;

/**
 * F06: ciclo de vida da aplicação.
 * Subida: testa o acesso ao banco, registra o resultado e publica os serviços
 * no ServletContext. Encerramento: registra a parada.
 */
@WebListener
public class AppListener implements ServletContextListener {

    private static final Logger LOG = Logger.getLogger(AppListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();
        ConnectionFactory fabrica = new ConexaoDireta(
                ctx.getInitParameter("db.url"),
                ctx.getInitParameter("db.usuario"),
                ctx.getInitParameter("db.senha"));

        try (Connection c = fabrica.getConnection()) {
            DatabaseMetaData md = c.getMetaData();
            boolean valida = c.isValid(2);
            LOG.info(String.format("[LabReserva] %s - banco %s: %s %s (%s)", LocalDateTime.now(),
                    valida ? "OK" : "SEM RESPOSTA", md.getDatabaseProductName(), md.getDatabaseProductVersion(), md.getURL()));
        } catch (Exception e) {
            LOG.severe("[LabReserva] " + LocalDateTime.now() + " - FALHA ao acessar o banco: " + e.getMessage());
        }

        ctx.setAttribute(Servicos.ATRIBUTO_CONTEXTO, new Servicos(fabrica));
        LOG.info("[LabReserva] aplicação iniciada em " + ctx.getContextPath());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOG.info("[LabReserva] " + LocalDateTime.now() + " - aplicação encerrada.");
    }
}
