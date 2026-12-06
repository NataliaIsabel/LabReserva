package br.edu.ifsp.labreserva.dao;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/** N02: conexões obtidas por lookup JNDI do DataSource declarado em META-INF/context.xml. */
public class JndiConnectionFactory implements ConnectionFactory {

    public static final String NOME_JNDI = "java:comp/env/jdbc/LabReservaDB";

    private final DataSource dataSource;

    public JndiConnectionFactory() {
        try {
            this.dataSource = (DataSource) new InitialContext().lookup(NOME_JNDI);
        } catch (NamingException e) {
            throw new IllegalStateException("DataSource " + NOME_JNDI + " não encontrado. Confira o context.xml.", e);
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        // close() nesta conexão devolve ao pool em vez de fechar o socket
        return dataSource.getConnection();
    }
}
