package estoque;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// Responsável por abrir a conexão com o MySQL.
// Os dados de acesso ficam no arquivo db.properties, e não no código,
// assim a senha não vai parar no GitHub (o arquivo está no .gitignore).
public class Conexao {
    private static Properties config;

    private static Properties carregarConfig() {
        if (config == null) {
            config = new Properties();
            try (InputStream arquivo = abrirArquivoConfig()) {
                config.load(arquivo);
            } catch (IOException e) {
                throw new RuntimeException("Não consegui ler o db.properties: " + e.getMessage(), e);
            }
        }
        return config;
    }

    // Procura o db.properties: primeiro junto das classes (pasta estoque),
    // depois a partir da pasta onde o programa foi aberto.
    // Assim funciona rodando de qualquer pasta.
    private static InputStream abrirArquivoConfig() throws IOException {
        InputStream junto = Conexao.class.getResourceAsStream("db.properties");
        if (junto != null) {
            return junto;
        }
        String[] caminhos = {"estoque/db.properties", "db.properties"};
        for (String caminho : caminhos) {
            File arquivo = new File(caminho);
            if (arquivo.exists()) {
                return new FileInputStream(arquivo);
            }
        }
        throw new IOException("arquivo não encontrado. Copie db.properties.exemplo para "
                + "db.properties (na pasta estoque) e preencha a senha.");
    }

    public static Connection conectar() throws SQLException {
        Properties c = carregarConfig();
        try {
            return DriverManager.getConnection(
                    c.getProperty("url"),
                    c.getProperty("usuario"),
                    c.getProperty("senha"));
        } catch (SQLException e) {
            // Erro mais comum: o .jar do driver não está no classpath
            if (e.getMessage().contains("No suitable driver")) {
                throw new SQLException("Driver do MySQL não encontrado. Rode com "
                        + "-cp \"estoque/lib/*;.\" ou use o rodar.bat.", e);
            }
            throw e;
        }
    }
}
