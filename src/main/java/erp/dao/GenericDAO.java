package erp.dao;

import java.util.List;

public interface GenericDAO<T> {

    void inserir(T objeto);

    void atualizar(T objeto);

    void excluir(int id);

    T buscarPorId(int id);

    List<T> listarTodos();
}
