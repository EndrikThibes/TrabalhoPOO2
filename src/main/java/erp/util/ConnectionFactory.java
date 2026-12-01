package erp.util;

import erp.exception.DAOException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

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

    public static boolean testarConexao() {
        try (Connection con = getConnection()) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
