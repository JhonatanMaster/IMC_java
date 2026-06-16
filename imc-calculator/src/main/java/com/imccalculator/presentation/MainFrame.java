package com.imccalculator.presentation;

import com.imccalculator.application.service.IMCApplicationService;

import javax.swing.*;
import java.awt.*;

/**
 * Janela principal da aplicação de Calculadora de IMC.
 *
 * Responsabilidades:
 *   - Montar a janela Swing (JFrame) com o layout principal
 *   - Criar as abas: "Calcular IMC" e "Histórico"
 *   - Conectar o callback entre o painel de cálculo e o painel de histórico,
 *     garantindo que a tabela de histórico seja atualizada após cada cálculo
 *
 * Esta classe é puramente de apresentação — não conhece nenhuma regra de negócio.
 * Toda a lógica é delegada ao IMCApplicationService.
 */
public class MainFrame extends JFrame {

    private final IMCApplicationService applicationService;
    private HistoricoPanel historicoPanel;

    /**
     * Cria e configura a janela principal.
     *
     * @param applicationService serviço de aplicação injetado via construtor
     */
    public MainFrame(IMCApplicationService applicationService) {
        this.applicationService = applicationService;
        configurarJanela();
        construirUI();
    }

    /** Define as propriedades básicas da JFrame (título, tamanho, etc.). */
    private void configurarJanela() {
        setTitle("Calculadora de IMC — Índice de Massa Corporal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 520);
        setMinimumSize(new Dimension(600, 450));
        setLocationRelativeTo(null); // centraliza na tela
        setResizable(true);

        // Ícone e look-and-feel do sistema operacional
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Mantém o look-and-feel padrão se falhar
        }
    }

    /**
     * Constrói a interface com um JTabbedPane contendo duas abas:
     *   - Aba 1: formulário de cálculo (IMCCalculatorPanel)
     *   - Aba 2: tabela de histórico (HistoricoPanel)
     */
    private void construirUI() {
        // Cria o painel de histórico primeiro, pois ele é referenciado pelo callback
        historicoPanel = new HistoricoPanel(applicationService);

        // Cria o painel de cálculo com callback para atualizar o histórico automaticamente
        IMCCalculatorPanel calculadoraPanel = new IMCCalculatorPanel(
            applicationService,
            resultado -> historicoPanel.atualizarTabela() // callback lambda
        );

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        abas.addTab("  Calcular IMC  ", calculadoraPanel);
        abas.addTab("  Histórico  ", historicoPanel);

        // Atualiza a tabela de histórico quando o usuário clica na aba de histórico
        abas.addChangeListener(e -> {
            if (abas.getSelectedComponent() == historicoPanel) {
                historicoPanel.atualizarTabela();
            }
        });

        add(criarCabecalho(), BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
    }

    /** Cria o cabeçalho visual da janela com título e subtítulo. */
    private JPanel criarCabecalho() {
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(new Color(70, 130, 180));
        cabecalho.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel titulo = new JLabel("Calculadora de IMC");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Índice de Massa Corporal — Classificação OMS");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitulo.setForeground(new Color(220, 235, 255));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(titulo);
        textos.add(subtitulo);

        cabecalho.add(textos, BorderLayout.WEST);
        return cabecalho;
    }

    /** Cria o rodapé com a referência à OMS e a versão. */
    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(new Color(240, 240, 240));
        rodape.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));

        JLabel texto = new JLabel("Fórmula: IMC = Peso(kg) / Altura(m)²  |  Classificação: OMS");
        texto.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        texto.setForeground(Color.GRAY);

        JLabel versao = new JLabel("v1.0.0");
        versao.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        versao.setForeground(Color.GRAY);

        rodape.add(texto, BorderLayout.WEST);
        rodape.add(versao, BorderLayout.EAST);
        return rodape;
    }

    /** Exibe a janela na Event Dispatch Thread (EDT) do Swing. */
    public void exibir() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}
