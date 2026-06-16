package com.imccalculator.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para a entidade Paciente.
 *
 * Verificamos que as invariantes da entidade são sempre respeitadas:
 * nome não vazio, peso e altura dentro dos limites aceitos.
 */
@DisplayName("Paciente — validação das invariantes da entidade")
class PacienteTest {

    @Test
    @DisplayName("deve criar paciente com dados válidos")
    void deveCriarPacienteComDadosValidos() {
        Paciente paciente = new Paciente("Maria Oliveira", 65.0, 1.68);

        assertEquals("Maria Oliveira", paciente.getNome());
        assertEquals(65.0, paciente.getPesoKg());
        assertEquals(1.68, paciente.getAlturaMetros());
        assertNotNull(paciente.getId(), "ID deve ser gerado automaticamente");
    }

    @Test
    @DisplayName("deve remover espaços extras do nome")
    void deveRemoverEspacosExtrasDoNome() {
        Paciente paciente = new Paciente("  João Silva  ", 80.0, 1.75);
        assertEquals("João Silva", paciente.getNome());
    }

    @Test
    @DisplayName("deve lançar exceção para nome nulo")
    void deveLancarExcecaoParaNomeNulo() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
            () -> new Paciente(null, 70.0, 1.75));
        assertTrue(ex.getMessage().contains("Nome"));
    }

    @Test
    @DisplayName("deve lançar exceção para nome em branco")
    void deveLancarExcecaoParaNomeEmBranco() {
        assertThrows(IllegalArgumentException.class,
            () -> new Paciente("   ", 70.0, 1.75));
    }

    @Test
    @DisplayName("deve lançar exceção para peso zero")
    void deveLancarExcecaoParaPesoZero() {
        assertThrows(IllegalArgumentException.class,
            () -> new Paciente("Ana", 0.0, 1.60));
    }

    @Test
    @DisplayName("deve lançar exceção para peso negativo")
    void deveLancarExcecaoParaPesoNegativo() {
        assertThrows(IllegalArgumentException.class,
            () -> new Paciente("Ana", -10.0, 1.60));
    }

    @Test
    @DisplayName("deve lançar exceção para peso acima de 500 kg")
    void deveLancarExcecaoParaPesoAcimaDe500() {
        assertThrows(IllegalArgumentException.class,
            () -> new Paciente("Ana", 501.0, 1.60));
    }

    @Test
    @DisplayName("deve lançar exceção para altura zero")
    void deveLancarExcecaoParaAlturaZero() {
        assertThrows(IllegalArgumentException.class,
            () -> new Paciente("Ana", 60.0, 0.0));
    }

    @Test
    @DisplayName("deve lançar exceção para altura acima de 3 metros")
    void deveLancarExcecaoParaAlturaAcimaDe3() {
        assertThrows(IllegalArgumentException.class,
            () -> new Paciente("Ana", 60.0, 3.01));
    }

    @Test
    @DisplayName("dois pacientes criados com mesmos dados devem ter IDs diferentes")
    void doisPacientesDevemTerIDsDiferentes() {
        Paciente p1 = new Paciente("Carlos", 75.0, 1.80);
        Paciente p2 = new Paciente("Carlos", 75.0, 1.80);
        assertNotEquals(p1.getId(), p2.getId());
    }
}
