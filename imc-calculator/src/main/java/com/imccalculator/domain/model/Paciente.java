package com.imccalculator.domain.model;

import java.util.UUID;

/**
 * Entidade de domínio que representa um Paciente.
 *
 * Em DDD, uma Entidade é um objeto com identidade própria (ID) que persiste
 * ao longo do tempo, diferente de um Value Object que é definido apenas
 * pelos seus atributos.
 *
 * Invariantes desta entidade (regras que sempre devem ser verdadeiras):
 *   - nome não pode ser nulo ou em branco
 *   - peso deve ser positivo (0 < peso ≤ 500 kg)
 *   - altura deve ser positiva (0 < altura ≤ 3.0 m)
 */
public class Paciente {

    private final String id;
    private final String nome;
    private final double pesoKg;
    private final double alturaMetros;

    /**
     * Cria um Paciente com ID gerado automaticamente (UUID).
     * Usado quando o paciente ainda não foi persistido.
     *
     * @param nome         nome completo do paciente (não nulo/branco)
     * @param pesoKg       peso em quilogramas (deve ser entre 0 e 500)
     * @param alturaMetros altura em metros (deve ser entre 0 e 3.0)
     * @throws IllegalArgumentException se qualquer parâmetro violar as regras de negócio
     */
    public Paciente(String nome, double pesoKg, double alturaMetros) {
        this(UUID.randomUUID().toString(), nome, pesoKg, alturaMetros);
    }

    /**
     * Cria um Paciente com ID explícito.
     * Usado ao reconstruir a entidade a partir de um repositório.
     *
     * @param id           identificador único (UUID como String)
     * @param nome         nome completo do paciente
     * @param pesoKg       peso em quilogramas
     * @param alturaMetros altura em metros
     */
    public Paciente(String id, String nome, double pesoKg, double alturaMetros) {
        validarNome(nome);
        validarPeso(pesoKg);
        validarAltura(alturaMetros);

        this.id = id;
        this.nome = nome.trim();
        this.pesoKg = pesoKg;
        this.alturaMetros = alturaMetros;
    }

    public String getId() {
        return id;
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

    // --- Métodos de validação privados (protegem as invariantes da entidade) ---

    private void validarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do paciente não pode ser vazio.");
        }
    }

    private void validarPeso(double pesoKg) {
        if (pesoKg <= 0 || pesoKg > 500) {
            throw new IllegalArgumentException(
                "Peso inválido: " + pesoKg + " kg. Deve estar entre 0 e 500 kg.");
        }
    }

    private void validarAltura(double alturaMetros) {
        if (alturaMetros <= 0 || alturaMetros > 3.0) {
            throw new IllegalArgumentException(
                "Altura inválida: " + alturaMetros + " m. Deve estar entre 0 e 3.0 m.");
        }
    }

    @Override
    public String toString() {
        return "Paciente{id='" + id + "', nome='" + nome +
               "', peso=" + pesoKg + "kg, altura=" + alturaMetros + "m}";
    }
}
