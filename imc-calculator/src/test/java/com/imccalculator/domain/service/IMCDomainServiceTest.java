package com.imccalculator.domain.service;

import com.imccalculator.domain.model.ClassificacaoIMC;
import com.imccalculator.domain.model.Paciente;
import com.imccalculator.domain.model.ResultadoIMC;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para IMCDomainService.
 *
 * Verificamos:
 *   - A fórmula IMC = peso / (altura²) está correta
 *   - O serviço cria ResultadoIMC com classificação correta
 *   - Casos inválidos são tratados com exceção
 */
@DisplayName("IMCDomainService — cálculo e classificação de IMC")
class IMCDomainServiceTest {

    private IMCDomainService service;

    @BeforeEach
    void setUp() {
        service = new IMCDomainService();
    }

    @Test
    @DisplayName("deve calcular IMC corretamente: 70kg / 1.75m² = 22.86")
    void deveCalcularIMCCorretamente() {
        double resultado = service.calcularValorIMC(70.0, 1.75);

        // 70 / (1.75 * 1.75) = 70 / 3.0625 ≈ 22.857...
        assertEquals(22.857, resultado, 0.001);
    }

    @ParameterizedTest(name = "{0}kg / {1}m → IMC esperado ≈ {2}, classificação {3}")
    @CsvSource({
        "50.0, 1.75, 16.33, ABAIXO_DO_PESO",
        "70.0, 1.75, 22.86, PESO_NORMAL",
        "85.0, 1.75, 27.76, SOBREPESO",
        "100.0, 1.75, 32.65, OBESIDADE_GRAU_I",
        "110.0, 1.75, 35.92, OBESIDADE_GRAU_II",
        "130.0, 1.75, 42.45, OBESIDADE_GRAU_III",
    })
    @DisplayName("deve retornar a classificação OMS correta para cada faixa de peso")
    void deveRetornarClassificacaoCorreta(double peso, double altura,
                                          double imcEsperado, String classificacaoEsperada) {
        Paciente paciente = new Paciente("Teste", peso, altura);
        ResultadoIMC resultado = service.calcular(paciente);

        assertEquals(imcEsperado, resultado.getValorIMC(), 0.01,
            "Valor de IMC deve estar próximo do esperado");
        assertEquals(ClassificacaoIMC.valueOf(classificacaoEsperada), resultado.getClassificacao(),
            "Classificação deve ser " + classificacaoEsperada);
    }

    @Test
    @DisplayName("resultado deve conter referência ao paciente original")
    void resultadoDeveConterPacienteOriginal() {
        Paciente paciente = new Paciente("Fernanda", 60.0, 1.65);
        ResultadoIMC resultado = service.calcular(paciente);

        assertSame(paciente, resultado.getPaciente());
        assertEquals("Fernanda", resultado.getPaciente().getNome());
    }

    @Test
    @DisplayName("deve lançar exceção quando paciente for nulo")
    void deveLancarExcecaoParaPacienteNulo() {
        assertThrows(IllegalArgumentException.class, () -> service.calcular(null));
    }

    @Test
    @DisplayName("resultado deve registrar data/hora do cálculo")
    void resultadoDeveRegistrarDataHora() {
        Paciente paciente = new Paciente("Lucas", 75.0, 1.80);
        ResultadoIMC resultado = service.calcular(paciente);

        assertNotNull(resultado.getCalculadoEm());
        assertNotNull(resultado.getCalculadoEmFormatado());
        assertFalse(resultado.getCalculadoEmFormatado().isBlank());
    }

    @Test
    @DisplayName("IMC armazenado deve estar arredondado a 2 casas decimais")
    void imcDeveEstarArredondadoA2CasasDecimais() {
        // 70 / (1.75²) = 22.8571... → deve arredondar para 22.86
        Paciente paciente = new Paciente("Arredondamento", 70.0, 1.75);
        ResultadoIMC resultado = service.calcular(paciente);

        String imcStr = String.valueOf(resultado.getValorIMC());
        int indicePonto = imcStr.indexOf('.');
        if (indicePonto >= 0) {
            int casasDecimais = imcStr.length() - indicePonto - 1;
            assertTrue(casasDecimais <= 2,
                "IMC deve ter no máximo 2 casas decimais, mas foi: " + imcStr);
        }
    }
}
