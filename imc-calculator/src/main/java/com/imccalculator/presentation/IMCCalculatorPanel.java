package com.imccalculator.presentation;

import com.imccalculator.application.dto.PacienteDTO;
import com.imccalculator.application.dto.ResultadoIMCDTO;
import com.imccalculator.application.service.IMCApplicationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Painel principal da calculadora de IMC.
 *
 * Responsabilidades deste painel:
 *   - Exibir o formulário para entrada de nome, peso e altura
 *   - Acionar o cálculo ao clicar no botão
 *   - Exibir o resultado com cor e classificação
 *   - Notificar a janela principal quando o histórico for atualizado
 *       (via callback Consumer<ResultadoIMCDTO>)
 *
 * Este painel conhece apenas o IMCApplicationService — nunca acessa
 * o domínio diretamente, respeitando o isolamento de camadas.
 */
public class IMCCalculatorPanel extends JPanel {

    private final IMCApplicationService applicationService;
    private final Consumer<ResultadoIMCDTO> onResultadoCalculado;

    // --- Componentes do formulário ---
    private JTextField campoNome;
    private JTextField campoPeso;
    private JTextField campoAltura;

    // --- Componentes do resultado ---
    private JPanel painelResultado;
    private JLabel labelValorIMC;
    private JLabel labelClassificacao;
    private JLabel labelNomePaciente;
    private JLabel labelDataHora;

    /**
     * @param applicationService      serviço de aplicação que orquestra o cálculo
     * @param onResultadoCalculado    callback chamado após cada cálculo bem-sucedido;
     *                                permite que a janela pai atualize o painel de histórico
     */
    public IMCCalculatorPanel(IMCApplicationService applicationService,
                               Consumer<ResultadoIMCDTO> onResultadoCalculado) {
        this.applicationService = applicationService;
        this.onResultadoCalculado = onResultadoCalculado;
        inicializarUI();
    }

    /** Monta todos os componentes visuais do painel. */
    private void inicializarUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 245, 245));

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(criarPainelResultado(), BorderLayout.CENTER);
    }

    /**
     * Cria o formulário de entrada com campos de nome, peso, altura e botão calcular.
     */
    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 149, 237), 1),
                "  Dados do Paciente  ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13), new Color(70, 130, 180)
            ),
            new EmptyBorder(15, 20, 15, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Nome
        gbc.gridx = 0; gbc.gridy = 0;
        painel.add(criarLabel("Nome:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        campoNome = criarCampoTexto("Ex: João Silva");
        painel.add(campoNome, gbc);

        // Peso
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        painel.add(criarLabel("Peso (kg):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        campoPeso = criarCampoTexto("Ex: 70.5");
        painel.add(campoPeso, gbc);

        // Altura
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        painel.add(criarLabel("Altura (m):"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        campoAltura = criarCampoTexto("Ex: 1.75");
        painel.add(campoAltura, gbc);

        // Botão Calcular
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(15, 5, 5, 5);
        painel.add(criarBotaoCalcular(), gbc);

        return painel;
    }

    /**
     * Cria o painel de resultado, inicialmente oculto.
     * Torna-se visível após o primeiro cálculo bem-sucedido.
     */
    private JPanel criarPainelResultado() {
        painelResultado = new JPanel(new GridLayout(4, 1, 5, 5));
        painelResultado.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 149, 237), 1),
                "  Resultado  ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13), new Color(70, 130, 180)
            ),
            new EmptyBorder(15, 20, 15, 20)
        ));
        painelResultado.setVisible(false);

        labelNomePaciente = criarLabelResultado("", 14, Font.PLAIN, Color.DARK_GRAY);
        labelValorIMC     = criarLabelResultado("", 36, Font.BOLD, new Color(30, 30, 30));
        labelClassificacao = criarLabelResultado("", 18, Font.BOLD, Color.WHITE);
        labelDataHora     = criarLabelResultado("", 11, Font.PLAIN, Color.GRAY);

        labelClassificacao.setOpaque(true);
        labelClassificacao.setHorizontalAlignment(SwingConstants.CENTER);

        painelResultado.add(labelNomePaciente);
        painelResultado.add(labelValorIMC);
        painelResultado.add(labelClassificacao);
        painelResultado.add(labelDataHora);

        return painelResultado;
    }

    /**
     * Cria o botão "Calcular IMC" com ação de validação e cálculo.
     */
    private JButton criarBotaoCalcular() {
        JButton botao = new JButton("Calcular IMC");
        botao.setFont(new Font("Segoe UI", Font.BOLD, 14));
        botao.setBackground(new Color(70, 130, 180));
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorderPainted(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setPreferredSize(new Dimension(200, 40));

        // Efeito hover
        botao.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                botao.setBackground(new Color(50, 100, 160));
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                botao.setBackground(new Color(70, 130, 180));
            }
        });

        botao.addActionListener(e -> aoClicarCalcular());
        return botao;
    }

    /**
     * Ação executada quando o botão "Calcular IMC" é clicado.
     *
     * Fluxo:
     *   1. Valida e coleta os campos da UI
     *   2. Chama o Application Service
     *   3. Atualiza o painel de resultado
     *   4. Notifica o callback para atualizar o histórico
     *   5. Exibe diálogo de erro se os dados forem inválidos
     */
    private void aoClicarCalcular() {
        try {
            String nome = campoNome.getText().trim();
            double peso = Double.parseDouble(campoPeso.getText().trim().replace(",", "."));
            double altura = Double.parseDouble(campoAltura.getText().trim().replace(",", "."));

            PacienteDTO dto = new PacienteDTO(nome, peso, altura);
            ResultadoIMCDTO resultado = applicationService.calcularERegistrar(dto);

            exibirResultado(resultado);
            onResultadoCalculado.accept(resultado);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Peso e Altura devem ser números válidos.\nUse ponto como separador decimal (ex: 1.75)",
                "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                e.getMessage(), "Erro de validação", JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Atualiza os componentes visuais com os dados do resultado e torna o painel visível.
     *
     * @param resultado DTO com todos os dados a exibir
     */
    private void exibirResultado(ResultadoIMCDTO resultado) {
        Color cor = Color.decode(resultado.getCorClassificacao());

        labelNomePaciente.setText("Paciente: " + resultado.getNomePaciente() +
            String.format("  |  Peso: %.1f kg  |  Altura: %.2f m",
                resultado.getPesoKg(), resultado.getAlturaMetros()));
        labelValorIMC.setText("IMC: " + resultado.getValorIMCFormatado());
        labelClassificacao.setText(resultado.getClassificacao());
        labelClassificacao.setBackground(cor);
        labelDataHora.setText("Calculado em: " + resultado.getDataHora());

        painelResultado.setVisible(true);
        revalidate();
        repaint();
    }

    // --- Fábricas de componentes auxiliares ---

    private JLabel criarLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }

    private JTextField criarCampoTexto(String placeholder) {
        JTextField campo = new JTextField(20);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setToolTipText(placeholder);
        campo.setPreferredSize(new Dimension(200, 30));
        return campo;
    }

    private JLabel criarLabelResultado(String texto, int tamanho, int estilo, Color cor) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Segoe UI", estilo, tamanho));
        label.setForeground(cor);
        label.setBorder(new EmptyBorder(4, 10, 4, 10));
        return label;
    }
}
