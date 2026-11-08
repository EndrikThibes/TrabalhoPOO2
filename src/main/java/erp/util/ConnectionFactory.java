package erp.util;

import erp.exception.DAOException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Abre conexões com o MySQL usando as configurações de db.properties
 * (src/main/resources). Todos os DAOs pegam a conexão daqui.
 */
public final class ConnectionFactory {

    private static final String ARQUIVO_CONFIG = "/db.properties";
    private static final Properties CONFIG = carregarConfiguracao();

    private ConnectionFactory() {
    }

    private static Properties carregarConfiguracao() {
        Properties props = new Properties();
        try (InputStream in = ConnectionFactory.class.getResourceAsStream(ARQUIVO_CONFIG)) {
            if (in == null) {
                throw new IllegalStateException("Arquivo " + ARQUIVO_CONFIG + " não encontrado");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler " + ARQUIVO_CONFIG, e);
        }
        // Permite sobrescrever pela linha de comando: -Ddb.url=... -Ddb.usuario=... -Ddb.senha=...
        for (String chave : new String[]{"db.url", "db.usuario", "db.senha"}) {
            String valor = System.getProperty(chave);
            if (valor != null) {
                props.setProperty(chave, valor);
            }
        }
        return props;
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                    CONFIG.getProperty("db.url"),
                    CONFIG.getProperty("db.usuario"),
                    CONFIG.getProperty("db.senha", ""));
        } catch (SQLException e) {
            throw new DAOException("Não foi possível conectar ao banco de dados. "
                    + "Verifique se o MySQL está ligado e se o banco erp_jc foi criado "
                    + "(banco/script.sql).", e);
        }
    }

    /** Usado na abertura do sistema para avisar cedo se o banco está fora do ar. */
    public static boolean testarConexao() {
        try (Connection c = getConnection()) {
            return c.isValid(2);
        } catch (SQLException | DAOException e) {
            return false;
        }
    }
}
