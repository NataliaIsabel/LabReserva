package br.edu.ifsp.labreserva.dao;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * De onde vêm as conexões. Na web: JndiConnectionFactory (pool do Tomcat).
 * No importador de linha de comando: cli.ConexaoLinhaDeComando (DriverManager).
 * Os serviços só conhecem esta interface.
 */
@FunctionalInterface
public interface ConnectionFactory {
    Connection getConnection() throws SQLException;
}
