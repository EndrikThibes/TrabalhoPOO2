package erp.dao;

import java.util.List;

/**
 * Interface com as operações básicas (CRUD) que todo DAO precisa ter.
 * O T é o tipo da classe do modelo (Produto, Cliente...).
 */
public interface GenericDAO<T> {

    // insere no banco e coloca o id gerado no próprio objeto
    void inserir(T objeto);

    void atualizar(T objeto);

    void excluir(int id);

    // retorna null se não encontrar
    T buscarPorId(int id);

    List<T> listarTodos();
}
