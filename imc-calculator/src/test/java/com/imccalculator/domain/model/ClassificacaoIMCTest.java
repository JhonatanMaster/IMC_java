package com.imccalculator.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para o enum ClassificacaoIMC.
 *
 * Verificamos se as faixas de classificação OMS estão corretas e se
 * os casos de borda (limites das faixas) são tratados adequadamente.
 */
@DisplayName("ClassificacaoIMC — classificação por valor de IMC")
class ClassificacaoIMCTest {

    @ParameterizedTest(name = "IMC {0} → {1}")
    @CsvSource({
        "10.0,  ABAIXO_DO_PESO",
        "18.4,  ABAIXO_DO_PESO",
        "18.5,  PESO_NORMAL",
        "22.0,  PESO_NORMAL",
        "24.9,  PESO_NORMAL",
        "25.0,  SOBREPESO",
        "27.5,  SOBREPESO",
        "29.9,  SOBREPESO",
        "30.0,  OBESIDADE_GRAU_I",
        "32.0,  OBESIDADE_GRAU_I",
        "34.9,  OBESIDADE_GRAU_I",
        "35.0,  OBESIDADE_GRAU_II",
        "37.5,  OBESIDADE_GRAU_II",
        "39.9,  OBESIDADE_GRAU_II",
        "40.0,  OBESIDADE_GRAU_III",
        "50.0,  OBESIDADE_GRAU_III",
    })
    @DisplayName("deve classificar corretamente por faixa de IMC")
    void deveClassificarCorretamentePorFaixa(double imc, String classificacaoEsperada) {
        ClassificacaoIMC resultado = ClassificacaoIMC.classificarPorValor(imc);
        assertEquals(ClassificacaoIMC.valueOf(classificacaoEsperada), resultado);
    }

    @Test
    @DisplayName("deve lançar exceção para IMC zero")
    void deveLancarExcecaoParaIMCZero() {
        assertThrows(IllegalArgumentException.class,
            () -> ClassificacaoIMC.classificarPorValor(0));
    }

    @Test
    @DisplayName("deve lançar exceção para IMC negativo")
    void deveLancarExcecaoParaIMCNegativo() {
        assertThrows(IllegalArgumentException.class,
            () -> ClassificacaoIMC.classificarPorValor(-5.0));
    }

    @Test
    @DisplayName("cada classificação deve ter descrição e cor definidas")
    void cadaClassificacaoDeveTermDescricaoECor() {
        for (ClassificacaoIMC c : ClassificacaoIMC.values()) {
            assertNotNull(c.getDescricao(), "Descrição não pode ser nula para " + c);
            assertFalse(c.getDescricao().isBlank(), "Descrição não pode ser vazia para " + c);
            assertNotNull(c.getCorHex(), "Cor hex não pode ser nula para " + c);
            assertTrue(c.getCorHex().startsWith("#"), "Cor deve começar com # para " + c);
        }
    }
}
