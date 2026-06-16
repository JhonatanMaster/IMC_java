package com.imccalculator.application.dto;

/**
 * Data Transfer Object (DTO) que carrega os dados de entrada do usuário.
 *
 * Um DTO é um objeto simples de transporte — sem lógica de negócio.
 * Ele representa os dados que chegam da camada de apresentação (GUI)
 * para a camada de aplicação, desacoplando as duas camadas.
 *
 * Por que usar DTO e não passar Paciente diretamente?
 *   - A GUI trabalha com Strings; o domínio trabalha com tipos corretos (double).
 *   - O DTO permite que a camada de apresentação envie dados "crus" sem
 *     precisar conhecer as regras de construção de Paciente.
 */
public class PacienteDTO {

    private final String nome;
    private final double pesoKg;
    private final double alturaMetros;

    /**
     * @param nome         nome digitado pelo usuário
     * @param pesoKg       peso em kg digitado pelo usuário
     * @param alturaMetros altura em metros digitada pelo usuário
     */
    public PacienteDTO(String nome, double pesoKg, double alturaMetros) {
        this.nome = nome;
        this.pesoKg = pesoKg;
        this.alturaMetros = alturaMetros;
    }

    public String getNome() {
        return nome;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public double getAlturaMetros() {
        return alturaMetros;
    }
}
