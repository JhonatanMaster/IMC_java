package com.imccalculator.application.service;

import com.imccalculator.application.dto.PacienteDTO;
import com.imccalculator.application.dto.ResultadoIMCDTO;
import com.imccalculator.domain.model.ClassificacaoIMC;
import com.imccalculator.domain.model.Paciente;
import com.imccalculator.domain.model.ResultadoIMC;
import com.imccalculator.domain.repository.PacienteRepository;
import com.imccalculator.domain.service.IMCDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para IMCApplicationService usando Mockito.
 *
 * Por que usar mocks aqui?
 *   O ApplicationService orquestra colaboradores (Domain Service e Repositório).
 *   Com Mockito, substituímos esses colaboradores por "dublês" controláveis,
 *   isolando o comportamento do ApplicationService de suas dependências.
 *   Isso garante que um teste falho aponta exatamente para o ApplicationService,
 *   não para o DomainService ou repositório.
 *
 * @ExtendWith(MockitoExtension.class) — integra Mockito com JUnit 5 automaticamente
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("IMCApplicationService — orquestração dos casos de uso")
class IMCApplicationServiceTest {

    @Mock
    private IMCDomainService domainService;

    @Mock
    private PacienteRepository repository;

    private IMCApplicationService applicationService;

    @BeforeEach
    void setUp() {
        applicationService = new IMCApplicationService(domainService, repository);
    }

    // -----------------------------------------------------------------------
    // Testes do caso de uso: calcularERegistrar
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("deve retornar DTO com dados corretos após calcular e registrar")
    void deveRetornarDTOCorretoAposCalcular() {
        PacienteDTO dto = new PacienteDTO("João", 70.0, 1.75);

        Paciente pacienteEsperado = new Paciente("João", 70.0, 1.75);
        ResultadoIMC resultadoEsperado = new ResultadoIMC(
            pacienteEsperado, 22.86, ClassificacaoIMC.PESO_NORMAL,
            LocalDateTime.of(2026, 6, 15, 10, 0, 0)
        );

        // Configura o mock: quando o domainService.calcular() for chamado
        // com qualquer Paciente, retorna o resultadoEsperado
        when(domainService.calcular(any(Paciente.class))).thenReturn(resultadoEsperado);

        ResultadoIMCDTO resultado = applicationService.calcularERegistrar(dto);

        assertNotNull(resultado);
        assertEquals("João", resultado.getNomePaciente());
        assertEquals(22.86, resultado.getValorIMC());
        assertEquals("Peso Normal", resultado.getClassificacao());
        assertEquals("#81C784", resultado.getCorClassificacao());
    }

    @Test
    @DisplayName("deve salvar o resultado no repositório após calcular")
    void deveSalvarResultadoNoRepositorioAposCalcular() {
        PacienteDTO dto = new PacienteDTO("Maria", 60.0, 1.65);
        Paciente paciente = new Paciente("Maria", 60.0, 1.65);
        ResultadoIMC resultado = new ResultadoIMC(
            paciente, 22.04, ClassificacaoIMC.PESO_NORMAL
        );

        when(domainService.calcular(any(Paciente.class))).thenReturn(resultado);

        applicationService.calcularERegistrar(dto);

        // Verifica que o repositório.salvar() foi chamado exatamente 1 vez
        verify(repository, times(1)).salvar(resultado);
    }

    @Test
    @DisplayName("deve lançar exceção quando DTO for nulo")
    void deveLancarExcecaoQuandoDTOForNulo() {
        assertThrows(IllegalArgumentException.class,
            () -> applicationService.calcularERegistrar(null));

        // Garante que o domainService nunca foi invocado com DTO nulo
        verifyNoInteractions(domainService);
    }

    @Test
    @DisplayName("deve propagar exceção de validação da entidade Paciente")
    void devePropararExcecaoDaEntidadePaciente() {
        // Peso inválido: 0 kg
        PacienteDTO dtoInvalido = new PacienteDTO("Teste", 0.0, 1.75);

        // A exceção é lançada ao criar Paciente, antes de chegar ao domainService
        assertThrows(IllegalArgumentException.class,
            () -> applicationService.calcularERegistrar(dtoInvalido));

        verifyNoInteractions(domainService);
        verifyNoInteractions(repository);
    }

    // -----------------------------------------------------------------------
    // Testes do caso de uso: buscarHistorico
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("deve retornar lista de DTOs de histórico corretamente")
    void deveRetornarListaDeDTOsDeHistorico() {
        Paciente p1 = new Paciente("Ana", 55.0, 1.62);
        Paciente p2 = new Paciente("Pedro", 90.0, 1.80);

        List<ResultadoIMC> historico = List.of(
            new ResultadoIMC(p1, 20.96, ClassificacaoIMC.PESO_NORMAL),
            new ResultadoIMC(p2, 27.78, ClassificacaoIMC.SOBREPESO)
        );

        when(repository.buscarTodos()).thenReturn(historico);

        List<ResultadoIMCDTO> resultado = applicationService.buscarHistorico();

        assertEquals(2, resultado.size());
        assertEquals("Ana", resultado.get(0).getNomePaciente());
        assertEquals("Pedro", resultado.get(1).getNomePaciente());
        assertEquals("Sobrepeso", resultado.get(1).getClassificacao());
    }

    @Test
    @DisplayName("deve retornar lista vazia quando histórico estiver vazio")
    void deveRetornarListaVaziaQuandoHistoricoVazio() {
        when(repository.buscarTodos()).thenReturn(List.of());

        List<ResultadoIMCDTO> resultado = applicationService.buscarHistorico();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    // -----------------------------------------------------------------------
    // Testes do caso de uso: limparHistorico
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("deve delegar limpeza ao repositório")
    void deveDelegarLimpezaAoRepositorio() {
        applicationService.limparHistorico();

        verify(repository, times(1)).limpar();
    }

    // -----------------------------------------------------------------------
    // Testes do construtor
    // -----------------------------------------------------------------------

    @Test
    @DisplayName("deve lançar exceção quando domainService for nulo no construtor")
    void deveLancarExcecaoQuandoDomainServiceNuloNoConstrutor() {
        assertThrows(IllegalArgumentException.class,
            () -> new IMCApplicationService(null, repository));
    }

    @Test
    @DisplayName("deve lançar exceção quando repositório for nulo no construtor")
    void deveLancarExcecaoQuandoRepositorioNuloNoConstrutor() {
        assertThrows(IllegalArgumentException.class,
            () -> new IMCApplicationService(domainService, null));
    }
}
