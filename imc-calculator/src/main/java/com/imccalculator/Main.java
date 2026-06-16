package com.imccalculator;

import com.imccalculator.application.service.IMCApplicationService;
import com.imccalculator.domain.service.IMCDomainService;
import com.imccalculator.infrastructure.repository.PacienteRepositoryImpl;
import com.imccalculator.presentation.MainFrame;

import javax.swing.*;

/**
 * Ponto de entrada da aplicação Calculadora de IMC.
 *
 * Aqui fazemos a Composição de Dependências (Dependency Composition Root):
 * criamos as instâncias concretas de todas as camadas e as "ligamos" entre si.
 * Isso é o equivalente manual ao que frameworks como Spring fazem automaticamente.
 *
 * Ordem de criação (de baixo para cima nas camadas):
 *   1. Infrastructure  → PacienteRepositoryImpl
 *   2. Domain          → IMCDomainService
 *   3. Application     → IMCApplicationService (recebe os dois acima)
 *   4. Presentation    → MainFrame (recebe o ApplicationService)
 */
public class Main {

    public static void main(String[] args) {
        // 1. Infraestrutura: implementação concreta do repositório
        PacienteRepositoryImpl repositorio = new PacienteRepositoryImpl();

        // 2. Domínio: serviço de domínio com a lógica de cálculo
        IMCDomainService domainService = new IMCDomainService();

        // 3. Aplicação: orquestra domínio e infraestrutura
        IMCApplicationService applicationService =
            new IMCApplicationService(domainService, repositorio);

        // 4. Apresentação: janela principal da GUI Swing
        // Toda atualização de UI deve ocorrer na Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(applicationService);
            frame.exibir();
        });
    }
}
