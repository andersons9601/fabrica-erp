package br.com.fabrica.dao;

import java.util.List;

public interface IGenericDAO<T> {
    
    // Método para inserir um novo registro no banco
    void salvar(T entidade);

    // Método para atualizar um registro existente
    void atualizar(T entidade);

    // Método para deletar um registro pelo seu ID
    void excluir(int id);

    // Método para buscar um único registro pelo seu ID
    T buscarPorId(int id);

    // Método para listar todos os registros da tabela
    List<T> listarTodos();
}