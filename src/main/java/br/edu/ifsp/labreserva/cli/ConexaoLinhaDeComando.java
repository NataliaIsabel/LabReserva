package br.edu.ifsp.labreserva.cli;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * N02: o importador roda FORA do Tomcat, onde não existe JNDI nem pool.
 * Por isso ele monta a própria conexão com DriverManager, lendo url/usuário/senha
 * de um arquivo db.properties (fora do Git). Esta é a única classe do projeto que
 * usa DriverManager, e ela nunca é chamada dentro do Tomcat.
 */
public class ConexaoLinhaDeComando implements ConnectionFactory {

    private final String url;
    private final String usuario;
    private final String senha;

    public ConexaoLinhaDeComando(Path arquivoPropriedades) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(arquivoPropriedades)) {
            p.load(in);
        }
        this.url = obrigatoria(p, "db.url");
        this.usuario = obrigatoria(p, "db.usuario");
        this.senha = p.getProperty("db.senha", "");
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    private static String obrigatoria(Properties p, String chave) {
        String v = p.getProperty(chave);
        if (v == null || v.isBlank()) throw new IllegalArgumentException("Propriedade " + chave + " ausente no db.properties");
        return v.trim();
    }
}
