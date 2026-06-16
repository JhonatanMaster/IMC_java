package com.imccalculator.domain.model;

/**
 * Enum que representa as classificações de IMC segundo a Organização Mundial da Saúde (OMS).
 *
 * Cada valor carrega a descrição textual exibida ao usuário e a cor de fundo
 * sugerida para feedback visual na interface gráfica.
 *
 * Uso típico:
 *   ClassificacaoIMC c = ClassificacaoIMC.classificarPorValor(22.5);
 *   System.out.println(c.getDescricao()); // "Peso Normal"
 */
public enum ClassificacaoIMC {

    ABAIXO_DO_PESO("Abaixo do Peso", "#64B5F6"),       // azul claro
    PESO_NORMAL("Peso Normal", "#81C784"),              // verde
    SOBREPESO("Sobrepeso", "#FFD54F"),                  // amarelo
    OBESIDADE_GRAU_I("Obesidade Grau I", "#FF8A65"),   // laranja
    OBESIDADE_GRAU_II("Obesidade Grau II", "#E57373"), // vermelho claro
    OBESIDADE_GRAU_III("Obesidade Grau III (Mórbida)", "#B71C1C"); // vermelho escuro

    private final String descricao;
    private final String corHex;

    /**
     * @param descricao texto amigável exibido na UI
     * @param corHex    cor hexadecimal para feedback visual
     */
    ClassificacaoIMC(String descricao, String corHex) {
        this.descricao = descricao;
        this.corHex = corHex;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCorHex() {
        return corHex;
    }

    /**
     * Retorna a classificação correspondente a um valor de IMC, seguindo as faixas da OMS.
     *
     * Faixas:
     *   &lt; 18.5            → Abaixo do Peso
     *   18.5 ≤ IMC &lt; 25.0 → Peso Normal
     *   25.0 ≤ IMC &lt; 30.0 → Sobrepeso
     *   30.0 ≤ IMC &lt; 35.0 → Obesidade Grau I
     *   35.0 ≤ IMC &lt; 40.0 → Obesidade Grau II
     *   ≥ 40.0            → Obesidade Grau III
     *
     * @param imc valor calculado do Índice de Massa Corporal
     * @return a classificação correspondente
     * @throws IllegalArgumentException se o IMC for negativo ou zero
     */
    public static ClassificacaoIMC classificarPorValor(double imc) {
        if (imc <= 0) {
            throw new IllegalArgumentException("IMC deve ser um valor positivo, mas foi: " + imc);
        }

        if (imc < 18.5)  return ABAIXO_DO_PESO;
        if (imc < 25.0)  return PESO_NORMAL;
        if (imc < 30.0)  return SOBREPESO;
        if (imc < 35.0)  return OBESIDADE_GRAU_I;
        if (imc < 40.0)  return OBESIDADE_GRAU_II;
        return OBESIDADE_GRAU_III;
    }
}
