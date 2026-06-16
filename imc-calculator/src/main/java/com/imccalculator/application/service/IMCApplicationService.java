package com.imccalculator.application.service;

import com.imccalculator.application.dto.PacienteDTO;
import com.imccalculator.application.dto.ResultadoIMCDTO;
import com.imccalculator.domain.model.Paciente;
import com.imccalculator.domain.model.ResultadoIMC;
import com.imccalculator.domain.repository.PacienteRepository;
import com.imccalculator.domain.service.IMCDomainService;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Application Service que orquestra os casos de uso da calculadora de IMC.
 *
 * Em DDD, o Application Service fica entre a apresentação e o domínio.
 * Ele NÃO contém regras de negócio — apenas coordena:
 *   1. Converte DTOs em entidades de domínio
 *   2. Delega a lógica para o Domain Service
 *   3. Persiste o resultado via repositório
 *   4. Converte o resultado de volta em DTO para a apresentação
 *
 * Esta classe é o ponto de entrada público da aplicação para a GUI.
 */
public class IMCApplicationService {

    private final IMCDomainService imcDomainService;
    private final PacienteRepository pacienteRepository;

    /**
     * Injeta as dependências via construtor (Injeção de Dependência manual).
     *
     * Receber dependências pelo construtor facilita os testes unitários,
     * pois permite substituir implementações reais por mocks (Mockito).
     *
     * @param imcDomainService    serviço de domínio para cálculo do IMC
     * @param pacienteRepository  repositório para persistir e consultar resultados
     */
    public IMCApplicationService(IMCDomainService imcDomainService,
                                  PacienteRepository pacienteRepository) {
        if (imcDomainService == null || pacienteRepository == null) {
            throw new IllegalArgumentException("Dependências não podem ser nulas.");
        }
        this.imcDomainService = imcDomainService;
        this.pacienteRepository = pacienteRepository;
    }

    /**
     * Caso de uso principal: calcula o IMC e salva no histórico.
     *
     * Fluxo:
     *   DTO de entrada → Paciente (entidade) → IMC calculado (domain service)
     *   → ResultadoIMC salvo (repositório) → DTO de saída para a GUI
     *
     * @param dto dados do paciente vindos da GUI
     * @return ResultadoIMCDTO pronto para ser exibido na tela
     * @throws IllegalArgumentException se o DTO tiver dados inválidos
     */
    public ResultadoIMCDTO calcularERegistrar(PacienteDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Dados do paciente não podem ser nulos.");
        }

        // 1. Cria a entidade de domínio (validação ocorre aqui)
        Paciente paciente = new Paciente(dto.getNome(), dto.getPesoKg(), dto.getAlturaMetros());

        // 2. Delega o cálculo para o Domain Service
        ResultadoIMC resultado = imcDomainService.calcular(paciente);

        // 3. Persiste via repositório
        pacienteRepository.salvar(resultado);

        // 4. Converte para DTO de saída e retorna para a GUI
        return converterParaDTO(resultado);
    }

    /**
     * Caso de uso: busca todo o histórico de cálculos já realizados.
     *
     * @return lista de DTOs prontos para exibição na tabela de histórico
     */
    public List<ResultadoIMCDTO> buscarHistorico() {
        return pacienteRepository.buscarTodos()
                .stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    /**
     * Caso de uso: limpa todo o histórico de cálculos.
     */
    public void limparHistorico() {
        pacienteRepository.limpar();
    }

    /**
     * Converte um ResultadoIMC (domínio) em ResultadoIMCDTO (apresentação).
     * Método privado pois é um detalhe de implementação interno ao serviço.
     */
    private ResultadoIMCDTO converterParaDTO(ResultadoIMC resultado) {
        return new ResultadoIMCDTO(
            resultado.getPaciente().getNome(),
            resultado.getValorIMC(),
            resultado.getClassificacao().getDescricao(),
            resultado.getClassificacao().getCorHex(),
            resultado.getCalculadoEmFormatado(),
            resultado.getPaciente().getPesoKg(),
            resultado.getPaciente().getAlturaMetros()
        );
    }
}
