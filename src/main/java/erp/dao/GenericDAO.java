package erp.dao;

import java.util.List;

/**
 * Operações básicas (CRUD) que todo DAO oferece.
 *
 * @param <T> entidade do modelo
 */
public interface GenericDAO<T> {

    /** Insere e preenche o id gerado no próprio objeto. */
    void inserir(T entidade);

    void atualizar(T entidade);

    void excluir(int id);

    /** @return a entidade ou null se não existir */
    T buscarPorId(int id);

    List<T> listarTodos();
}
