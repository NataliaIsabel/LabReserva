package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.DataAccessException;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Onde as transações acontecem. Todo método de serviço passa por aqui:
 *  executar(): abre a conexão, desliga o autocommit, faz commit no fim
 *   ou rollback em QUALQUER exceção (inclusive as de regra de negócio);
 *  ler(): só leitura, sem transação explícita.
 * try-with-resources garante que a conexão é fechada mesmo com exceção.
 */
final class Transacao {

    @FunctionalInterface
    interface Trabalho<T> {
        T executar(Connection c) throws SQLException;
    }

    private Transacao() { }

    static <T> T executar(ConnectionFactory fabrica, Trabalho<T> trabalho) {
        try (Connection c = fabrica.getConnection()) {
        	
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            c.setAutoCommit(false);
            try {
                T resultado = trabalho.executar(c);
                c.commit();
                return resultado;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro de banco de dados: " + e.getMessage(), e);
        }
    }

    static <T> T ler(ConnectionFactory fabrica, Trabalho<T> trabalho) {
        try (Connection c = fabrica.getConnection()) {
            return trabalho.executar(c);
        } catch (SQLException e) {
            throw new DataAccessException("Erro de banco de dados: " + e.getMessage(), e);
        }
    }
}
