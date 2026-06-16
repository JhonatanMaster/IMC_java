package com.imccalculator.domain.repository;

import com.imccalculator.domain.model.ResultadoIMC;

import java.util.List;

/**
 * Interface de repositório para persistência de ResultadoIMC.
 *
 * Em DDD, o repositório é definido na camada de domínio como uma abstração (interface).
 * A implementação concreta fica na camada de infraestrutura, isolando o domínio
 * de detalhes técnicos (banco de dados, arquivo, memória, etc.).
 *
 * Isso segue o princípio de Inversão de Dependência (SOLID): o domínio depende
 * de abstrações, não de implementações concretas.
 */
public interface PacienteRepository {

    /**
     * Persiste um resultado de cálculo de IMC.
     *
     * @param resultado resultado a ser salvo (não nulo)
     */
    void salvar(ResultadoIMC resultado);

    /**
     * Retorna todos os resultados armazenados, em ordem de inserção.
     *
     * @return lista imutável de resultados; nunca retorna null
     */
    List<ResultadoIMC> buscarTodos();

    /**
     * Remove todos os registros do repositório.
     * Útil para limpar o histórico durante testes ou por ação do usuário.
     */
    void limpar();

    /**
     * Retorna a quantidade de resultados armazenados.
     *
     * @return número de registros
     */
    int contarRegistros();
}
