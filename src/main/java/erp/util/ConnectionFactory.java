package erp.util;

import erp.exception.DAOException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Abre a conexão com o MySQL. Os dados (url, usuário e senha) ficam no
 * arquivo db.properties, na pasta src/main/resources.
 */
public class ConnectionFactory {

    public static Connection getConnection() {
        Properties config = new Properties();
        try (InputStream arquivo = ConnectionFactory.class.getResourceAsStream("/db.properties")) {
            if (arquivo == null) {
                throw new DAOException("Arquivo db.properties não encontrado.");
            }
            config.load(arquivo);
        } catch (IOException e) {
            throw new DAOException("Não foi possível ler o arquivo db.properties.", e);
        }

        try {
            return DriverManager.getConnection(
                    config.getProperty("db.url"),
                    config.getProperty("db.usuario"),
                    config.getProperty("db.senha", ""));
        } catch (SQLException e) {
            throw new DAOException("Não foi possível conectar ao banco de dados. "
                    + "Verifique se o MySQL está ligado e se o banco erp_jc foi criado "
                    + "(banco/script.sql).", e);
        }
    }

    // usado quando o sistema abre, para avisar logo se o banco está fora do ar
    public static boolean testarConexao() {
        try (Connection con = getConnection()) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
