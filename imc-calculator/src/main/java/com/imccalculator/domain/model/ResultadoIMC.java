package com.imccalculator.domain.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Value Object que representa o resultado de um cálculo de IMC.
 *
 * Em DDD, um Value Object NÃO tem identidade própria — dois ResultadoIMC com os
 * mesmos valores são considerados iguais. Por isso ele é imutável (todos os campos
 * são final) e equals/hashCode são baseados nos valores, não no endereço de memória.
 *
 * Contém:
 *   - referência ao Paciente avaliado
 *   - valor calculado do IMC (double arredondado a 2 casas)
 *   - classificação segundo a OMS
 *   - momento em que o cálculo foi realizado
 */
public class ResultadoIMC {

    private static final DateTimeFormatter FORMATTER =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final Paciente paciente;
    private final double valorIMC;
    private final ClassificacaoIMC classificacao;
    private final LocalDateTime calculadoEm;

    /**
     * Cria um resultado de IMC com data/hora atual.
     *
     * @param paciente     entidade do paciente avaliado (não nulo)
     * @param valorIMC     valor do IMC já calculado (deve ser positivo)
     * @param classificacao classificação OMS correspondente ao valor (não nulo)
     */
    public ResultadoIMC(Paciente paciente, double valorIMC, ClassificacaoIMC classificacao) {
        this(paciente, valorIMC, classificacao, LocalDateTime.now());
    }

    /**
     * Cria um resultado com data/hora explícita.
     * Usado principalmente nos testes para controlar o momento do cálculo.
     *
     * @param paciente     entidade do paciente avaliado
     * @param valorIMC     valor do IMC calculado
     * @param classificacao classificação OMS
     * @param calculadoEm  data/hora do cálculo
     */
    public ResultadoIMC(Paciente paciente, double valorIMC,
                        ClassificacaoIMC classificacao, LocalDateTime calculadoEm) {
        if (paciente == null) {
            throw new IllegalArgumentException("Paciente não pode ser nulo.");
        }
        if (classificacao == null) {
            throw new IllegalArgumentException("Classificação não pode ser nula.");
        }
        if (valorIMC <= 0) {
            throw new IllegalArgumentException("Valor de IMC deve ser positivo: " + valorIMC);
        }

        this.paciente = paciente;
        this.valorIMC = Math.round(valorIMC * 100.0) / 100.0; // arredonda a 2 casas decimais
        this.classificacao = classificacao;
        this.calculadoEm = calculadoEm;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public double getValorIMC() {
        return valorIMC;
    }

    public ClassificacaoIMC getClassificacao() {
        return classificacao;
    }

    public LocalDateTime getCalculadoEm() {
        return calculadoEm;
    }

    /** Retorna a data/hora formatada para exibição na UI. */
    public String getCalculadoEmFormatado() {
        return calculadoEm.format(FORMATTER);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResultadoIMC other)) return false;
        return Double.compare(valorIMC, other.valorIMC) == 0
            && paciente.getId().equals(other.paciente.getId())
            && classificacao == other.classificacao
            && calculadoEm.equals(other.calculadoEm);
    }

    @Override
    public int hashCode() {
        int result = paciente.getId().hashCode();
        result = 31 * result + Double.hashCode(valorIMC);
        result = 31 * result + classificacao.hashCode();
        result = 31 * result + calculadoEm.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "ResultadoIMC{paciente='" + paciente.getNome() +
               "', imc=" + valorIMC +
               ", classificacao='" + classificacao.getDescricao() +
               "', em=" + getCalculadoEmFormatado() + "}";
    }
}
