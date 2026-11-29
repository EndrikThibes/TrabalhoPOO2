package erp.dao;

import erp.exception.DAOException;
import erp.util.ConnectionFactory;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Base dos DAOs JDBC. Cuida de abrir/fechar conexão, preencher parâmetros
 * e converter SQLException em DAOException. As subclasses só dizem qual é a
 * tabela, como montar o objeto a partir do ResultSet e como gravar.
 *
 * @param <T> entidade do modelo
 */
public abstract class AbstractDAO<T> implements GenericDAO<T> {

    /** Nome da tabela (a consulta base usa o apelido "t"). */
    protected abstract String getTabela();

    /** Monta o objeto a partir da linha atual do ResultSet. */
    protected abstract T mapear(ResultSet rs) throws SQLException;

    /** SELECT usado por buscarPorId/listarTodos. Subclasses podem trocar para fazer JOIN. */
    protected String getSelectBase() {
        return "SELECT t.* FROM " + getTabela() + " t";
    }

    /** Ordenação padrão de listarTodos. */
    protected String getOrdenacao() {
        return "t.id";
    }

    protected Connection getConnection() {
        return ConnectionFactory.getConnection();
    }

    @Override
    public T buscarPorId(int id) {
        List<T> lista = consultar(getSelectBase() + " WHERE t.id = ?", id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    @Override
    public List<T> listarTodos() {
        return consultar(getSelectBase() + " ORDER BY " + getOrdenacao());
    }

    @Override
    public void excluir(int id) {
        try {
            executar("DELETE FROM " + getTabela() + " WHERE id = ?", id);
        } catch (DAOException e) {
            if (e.getCause() instanceof SQLIntegrityConstraintViolationException) {
                throw new DAOException("Este registro está sendo usado em outro cadastro e não pode ser excluído. "
                        + "Marque como inativo.", e.getCause());
            }
            throw e;
        }
    }

    // ---------- utilitários para as subclasses ----------

    /** Executa um SELECT e devolve a lista mapeada. */
    protected List<T> consultar(String sql, Object... parametros) {
        List<T> lista = new ArrayList<>();
        try (Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, parametros);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao consultar " + getTabela() + ": " + e.getMessage(), e);
        }
        return lista;
    }

    /** Executa INSERT/UPDATE/DELETE numa conexão própria. */
    protected int executar(String sql, Object... parametros) {
        try (Connection con = getConnection()) {
            return executar(con, sql, parametros);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    /** Executa usando uma conexão existente (para transações). */
    protected int executar(Connection con, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, parametros);
            return ps.executeUpdate();
        }
    }

    /** INSERT que devolve o id gerado (AUTO_INCREMENT). */
    protected int inserirRetornandoId(String sql, Object... parametros) {
        try (Connection con = getConnection()) {
            return inserirRetornandoId(con, sql, parametros);
        } catch (SQLException e) {
            throw traduzir(e);
        }
    }

    protected int inserirRetornandoId(Connection con, String sql, Object... parametros) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, parametros);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            throw new SQLException("O banco não devolveu o id gerado");
        }
    }

    protected DAOException traduzir(SQLException e) {
        if (e instanceof SQLIntegrityConstraintViolationException) {
            String msg = e.getMessage() != null && e.getMessage().contains("Duplicate")
                    ? "Já existe um cadastro com esse valor (" + e.getMessage() + ")"
                    : "Operação viola uma regra do banco: " + e.getMessage();
            return new DAOException(msg, e);
        }
        return new DAOException("Erro no banco de dados (" + getTabela() + "): " + e.getMessage(), e);
    }

    /** Preenche os "?" do SQL convertendo tipos Java para tipos JDBC. */
    private static void preencher(PreparedStatement ps, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            Object p = parametros[i];
            int pos = i + 1;
            if (p == null) {
                ps.setNull(pos, Types.NULL);
            } else if (p instanceof LocalDateTime ldt) {
                ps.setTimestamp(pos, Timestamp.valueOf(ldt));
            } else if (p instanceof LocalDate ld) {
                ps.setDate(pos, java.sql.Date.valueOf(ld));
            } else if (p instanceof Enum<?> en) {
                ps.setString(pos, en.name());
            } else if (p instanceof Character c) {
                ps.setString(pos, String.valueOf(c));
            } else if (p instanceof BigDecimal bd) {
                ps.setBigDecimal(pos, bd);
            } else {
                ps.setObject(pos, p);
            }
        }
    }

    // ---------- leitura segura de colunas ----------

    protected static LocalDateTime getDataHora(ResultSet rs, String coluna) throws SQLException {
        Timestamp ts = rs.getTimestamp(coluna);
        return ts == null ? null : ts.toLocalDateTime();
    }

    protected static LocalDate getData(ResultSet rs, String coluna) throws SQLException {
        java.sql.Date d = rs.getDate(coluna);
        return d == null ? null : d.toLocalDate();
    }

    protected static <E extends Enum<E>> E getEnum(ResultSet rs, String coluna, Class<E> tipo) throws SQLException {
        String valor = rs.getString(coluna);
        return valor == null ? null : Enum.valueOf(tipo, valor);
    }

    /** Valor vazio vira NULL no banco. */
    protected static String vazioParaNull(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
