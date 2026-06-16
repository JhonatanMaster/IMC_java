package com.imccalculator.presentation;

import com.imccalculator.application.dto.ResultadoIMCDTO;
import com.imccalculator.application.service.IMCApplicationService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Painel de histórico que exibe todos os cálculos de IMC já realizados na sessão.
 *
 * Usa um JTable com um DefaultTableModel não-editável para listar os resultados.
 * Cada linha representa um cálculo e é colorida de acordo com a classificação OMS.
 *
 * Expõe o método público {@link #atualizarTabela()} que é chamado pela janela
 * principal sempre que um novo cálculo é feito.
 */
public class HistoricoPanel extends JPanel {

    private final IMCApplicationService applicationService;

    private DefaultTableModel modeloTabela;
    private JTable tabela;
    private JLabel labelTotalRegistros;

    /** Cabeçalhos das colunas da tabela de histórico. */
    private static final String[] COLUNAS = {
        "#", "Nome", "Peso (kg)", "Altura (m)", "IMC", "Classificação", "Data/Hora"
    };

    /**
     * @param applicationService serviço de aplicação usado para buscar o histórico
     */
    public HistoricoPanel(IMCApplicationService applicationService) {
        this.applicationService = applicationService;
        inicializarUI();
    }

    /** Monta todos os componentes visuais do painel de histórico. */
    private void inicializarUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(245, 245, 245));

        add(criarCabecalho(), BorderLayout.NORTH);
        add(criarTabelaScrollable(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);
    }

    /** Cria o cabeçalho do painel com título e botão de limpar. */
    private JPanel criarCabecalho() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(new Color(245, 245, 245));

        JLabel titulo = new JLabel("Histórico de Cálculos");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titulo.setForeground(new Color(70, 130, 180));

        JButton botaoLimpar = new JButton("Limpar Histórico");
        botaoLimpar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        botaoLimpar.setBackground(new Color(220, 53, 69));
        botaoLimpar.setForeground(Color.WHITE);
        botaoLimpar.setFocusPainted(false);
        botaoLimpar.setBorderPainted(false);
        botaoLimpar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        botaoLimpar.addActionListener(e -> aoClicarLimpar());

        painel.add(titulo, BorderLayout.WEST);
        painel.add(botaoLimpar, BorderLayout.EAST);
        painel.setBorder(new EmptyBorder(0, 0, 10, 0));

        return painel;
    }

    /**
     * Cria o JTable dentro de um JScrollPane.
     * O modelo não permite edição das células pelo usuário.
     */
    private JScrollPane criarTabelaScrollable() {
        modeloTabela = new DefaultTableModel(COLUNAS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabela somente leitura
            }
        };

        tabela = new JTable(modeloTabela);
        tabela.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabela.setRowHeight(28);
        tabela.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabela.getTableHeader().setBackground(new Color(70, 130, 180));
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.setSelectionBackground(new Color(173, 216, 230));
        tabela.setGridColor(new Color(220, 220, 220));
        tabela.setShowGrid(true);

        // Larguras sugeridas para as colunas
        int[] larguras = {30, 140, 80, 80, 70, 150, 130};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }

        // Renderizador personalizado que colore a coluna "Classificação"
        tabela.getColumnModel().getColumn(5).setCellRenderer(new ClassificacaoCellRenderer());

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        return scroll;
    }

    /** Cria o rodapé com o contador de registros. */
    private JPanel criarRodape() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painel.setBackground(new Color(245, 245, 245));

        labelTotalRegistros = new JLabel("Total: 0 registros");
        labelTotalRegistros.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        labelTotalRegistros.setForeground(Color.GRAY);

        painel.add(labelTotalRegistros);
        return painel;
    }

    /**
     * Recarrega a tabela buscando todos os resultados do histórico via Application Service.
     * Chamado externamente (pela MainFrame) após cada novo cálculo.
     */
    public void atualizarTabela() {
        modeloTabela.setRowCount(0); // limpa as linhas atuais

        List<ResultadoIMCDTO> historico = applicationService.buscarHistorico();

        for (int i = 0; i < historico.size(); i++) {
            ResultadoIMCDTO dto = historico.get(i);
            modeloTabela.addRow(new Object[]{
                i + 1,
                dto.getNomePaciente(),
                String.format("%.1f", dto.getPesoKg()),
                String.format("%.2f", dto.getAlturaMetros()),
                dto.getValorIMCFormatado(),
                dto.getClassificacao(),
                dto.getDataHora()
            });
        }

        labelTotalRegistros.setText("Total: " + historico.size() + " registro(s)");
    }

    /**
     * Ação do botão "Limpar Histórico": pede confirmação ao usuário antes de limpar.
     */
    private void aoClicarLimpar() {
        int opcao = JOptionPane.showConfirmDialog(this,
            "Tem certeza que deseja limpar todo o histórico?",
            "Confirmar exclusão",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (opcao == JOptionPane.YES_OPTION) {
            applicationService.limparHistorico();
            atualizarTabela();
        }
    }

    /**
     * Renderizador de célula personalizado para a coluna "Classificação".
     *
     * Colore o fundo da célula com a cor correspondente à classificação OMS,
     * buscando a cor via ClassificacaoIMC baseado no texto da célula.
     */
    private static class ClassificacaoCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));

            if (!isSelected && value != null) {
                // Busca a cor correspondente ao texto da classificação
                String corHex = buscarCorPorDescricao(value.toString());
                if (corHex != null) {
                    setBackground(Color.decode(corHex));
                    setForeground(Color.WHITE);
                }
            }

            return this;
        }

        /** Mapeia o texto da classificação para a cor hex correspondente. */
        private String buscarCorPorDescricao(String descricao) {
            return switch (descricao) {
                case "Abaixo do Peso"               -> "#64B5F6";
                case "Peso Normal"                  -> "#81C784";
                case "Sobrepeso"                    -> "#FFD54F";
                case "Obesidade Grau I"             -> "#FF8A65";
                case "Obesidade Grau II"            -> "#E57373";
                case "Obesidade Grau III (Mórbida)" -> "#B71C1C";
                default                             -> null;
            };
        }
    }
}
