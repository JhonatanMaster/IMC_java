package com.imccalculator.domain.service;

import com.imccalculator.domain.model.ClassificacaoIMC;
import com.imccalculator.domain.model.Paciente;
import com.imccalculator.domain.model.ResultadoIMC;

/**
 * Domain Service responsável pela lógica de cálculo do IMC.
 *
 * Em DDD, um Domain Service encapsula regras de negócio que não pertencem
 * naturalmente a nenhuma Entidade ou Value Object. O cálculo de IMC envolve
 * um Paciente como entrada e produz um ResultadoIMC — é uma operação de domínio,
 * não um comportamento próprio do Paciente.
 *
 * Fórmula: IMC = peso(kg) / altura(m)²
 */
public class IMCDomainService {

    /**
     * Calcula o IMC do paciente e retorna o resultado com a classificação OMS.
     *
     * @param paciente entidade com peso e altura do paciente (não nulo)
     * @return ResultadoIMC contendo valor calculado e classificação
     * @throws IllegalArgumentException se paciente for nulo
     */
    public ResultadoIMC calcular(Paciente paciente) {
        if (paciente == null) {
            throw new IllegalArgumentException("Paciente não pode ser nulo para calcular IMC.");
        }

        double imc = calcularValorIMC(paciente.getPesoKg(), paciente.getAlturaMetros());
        ClassificacaoIMC classificacao = ClassificacaoIMC.classificarPorValor(imc);

        return new ResultadoIMC(paciente, imc, classificacao);
    }

    /**
     * Aplica a fórmula da OMS: IMC = peso / (altura * altura).
     *
     * Separado em método próprio para facilitar testes unitários isolados da fórmula.
     *
     * @param pesoKg       peso em quilogramas
     * @param alturaMetros altura em metros
     * @return valor bruto do IMC (sem arredondamento)
     */
    public double calcularValorIMC(double pesoKg, double alturaMetros) {
        return pesoKg / (alturaMetros * alturaMetros);
    }
}
