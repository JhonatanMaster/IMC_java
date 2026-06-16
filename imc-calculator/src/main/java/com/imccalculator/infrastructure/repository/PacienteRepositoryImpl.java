package com.imccalculator.infrastructure.repository;

import com.imccalculator.domain.model.ResultadoIMC;
import com.imccalculator.domain.repository.PacienteRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implementação in-memory (em memória) do repositório de ResultadoIMC.
 *
 * Em DDD, as implementações concretas de repositório ficam na camada de
 * infraestrutura, isoladas do domínio. Isso significa que:
 *   - O domínio só conhece a interface PacienteRepository
 *   - Podemos trocar esta implementação por JPA/Hibernate, SQLite, etc.
 *     sem alterar nenhuma linha de código do domínio ou da aplicação.
 *
 * Esta implementação usa uma lista em memória (ArrayList), que é reiniciada
 * cada vez que o programa fecha — adequado para demonstração e testes.
 */
public class PacienteRepositoryImpl implements PacienteRepository {

    /** Lista interna que simula o "banco de dados" em memória. */
    private final List<ResultadoIMC> registros = new ArrayList<>();

    /**
     * Adiciona um resultado à lista interna.
     *
     * @param resultado resultado a ser persistido (não nulo)
     * @throws IllegalArgumentException se resultado for nulo
     */
    @Override
    public void salvar(ResultadoIMC resultado) {
        if (resultado == null) {
            throw new IllegalArgumentException("Resultado não pode ser nulo para salvar.");
        }
        registros.add(resultado);
    }

    /**
     * Retorna uma cópia não-modificável da lista de resultados.
     *
     * Retornamos uma cópia para proteger o estado interno do repositório:
     * quem recebe a lista não deve conseguir alterá-la diretamente.
     *
     * @return lista imutável com todos os resultados em ordem de inserção
     */
    @Override
    public List<ResultadoIMC> buscarTodos() {
        return Collections.unmodifiableList(new ArrayList<>(registros));
    }

    /**
     * Esvazia a lista interna. Útil para o botão "Limpar Histórico" na UI.
     */
    @Override
    public void limpar() {
        registros.clear();
    }

    /**
     * @return número de registros armazenados atualmente
     */
    @Override
    public int contarRegistros() {
        return registros.size();
    }
}
