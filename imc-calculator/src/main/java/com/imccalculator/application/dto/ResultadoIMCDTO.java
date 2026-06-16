package com.imccalculator.application.dto;

/**
 * DTO de saída que carrega o resultado do cálculo de IMC para a camada de apresentação.
 *
 * A GUI não deve manipular objetos de domínio como ResultadoIMC diretamente,
 * pois isso criaria acoplamento entre a apresentação e o domínio.
 * Este DTO expõe apenas os dados necessários para renderizar a tela.
 */
public class ResultadoIMCDTO {

    private final String nomePaciente;
    private final double valorIMC;
    private final String classificacao;
    private final String corClassificacao;
    private final String dataHora;
    private final double pesoKg;
    private final double alturaMetros;

    /**
     * @param nomePaciente     nome do paciente para exibição
     * @param valorIMC         valor numérico do IMC (ex: 22.50)
     * @param classificacao    texto da classificação OMS (ex: "Peso Normal")
     * @param corClassificacao cor hex para colorir o resultado na UI (ex: "#81C784")
     * @param dataHora         data e hora formatada do cálculo
     * @param pesoKg           peso original do paciente
     * @param alturaMetros     altura original do paciente
     */
    public ResultadoIMCDTO(String nomePaciente, double valorIMC, String classificacao,
                           String corClassificacao, String dataHora,
                           double pesoKg, double alturaMetros) {
        this.nomePaciente = nomePaciente;
        this.valorIMC = valorIMC;
        this.classificacao = classificacao;
        this.corClassificacao = corClassificacao;
        this.dataHora = dataHora;
        this.pesoKg = pesoKg;
        this.alturaMetros = alturaMetros;
    }

    public String getNomePaciente() { return nomePaciente; }
    public double getValorIMC() { return valorIMC; }
    public String getClassificacao() { return classificacao; }
    public String getCorClassificacao() { return corClassificacao; }
    public String getDataHora() { return dataHora; }
    public double getPesoKg() { return pesoKg; }
    public double getAlturaMetros() { return alturaMetros; }

    /** Formata o IMC com 2 casas decimais para exibição. */
    public String getValorIMCFormatado() {
        return String.format("%.2f", valorIMC);
    }
}
