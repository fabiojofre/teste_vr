package com.jofre.client.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

import com.jofre.client.model.Loja;
import com.jofre.client.model.ProdutoLoja;

public class PedidoView {

    private final JFrame janela;
    private final JComboBox<Loja> comboLoja;
    private final DefaultComboBoxModel<Loja> modeloLoja;
    private final JTextField campoPesquisa;
    private final JButton botaoLupa;
    private final JLabel rotuloProduto;
    private final JTextField campoQuantidade;
    private final JLabel rotuloQuantidade;
    private final FiltroQuantidade filtroQuantidade;
    private final JButton botaoLancarItem;
    private final JButton botaoLancarPedido;
    private final JLabel rotuloMensagem;
    private final DefaultTableModel modeloItens;
    private final JTable tabelaItens;
    private final DefaultTableModel modeloPedidos;
    private final JTable tabelaPedidos;
    private boolean ajustandoLojas;

    public PedidoView() {
        janela = new JFrame("Pedidos");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setMinimumSize(new Dimension(860, 640));

        modeloLoja = new DefaultComboBoxModel<Loja>();
        comboLoja = new JComboBox<Loja>(modeloLoja);
        campoPesquisa = new JTextField(28);
        botaoLupa = new JButton(new IconeLupa());
        botaoLupa.setToolTipText("Consultar por descrição");
        rotuloProduto = new JLabel("Nenhum produto selecionado.");
        campoQuantidade = new JTextField(10);
        filtroQuantidade = new FiltroQuantidade();
        ((AbstractDocument) campoQuantidade.getDocument()).setDocumentFilter(filtroQuantidade);
        rotuloQuantidade = new JLabel("Selecione um produto para informar a quantidade.");
        botaoLancarItem = new JButton("Lançar item");
        botaoLancarPedido = new JButton("Lançar pedido");
        rotuloMensagem = new JLabel("Selecione a loja, lance os itens e depois lance o pedido.");

        modeloItens = new DefaultTableModel(
                new Object[] {"Id", "Descrição", "Unidade", "Quantidade", "Preço"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaItens = new JTable(modeloItens);
        tabelaItens.setRowHeight(22);
        tabelaItens.getTableHeader().setReorderingAllowed(false);

        modeloPedidos = new DefaultTableModel(
                new Object[] {"Id", "Data lançamento", "Loja", "Itens", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaPedidos = new JTable(modeloPedidos);
        tabelaPedidos.setRowHeight(24);
        tabelaPedidos.getTableHeader().setReorderingAllowed(false);
        tabelaPedidos.getColumnModel().getColumn(0).setPreferredWidth(230);
        tabelaPedidos.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabelaPedidos.getColumnModel().getColumn(2).setPreferredWidth(140);
        tabelaPedidos.getColumnModel().getColumn(3).setPreferredWidth(220);
        tabelaPedidos.getColumnModel().getColumn(4).setPreferredWidth(220);

        janela.setLayout(new BorderLayout(8, 8));
        janela.add(criarFormulario(), BorderLayout.NORTH);
        janela.add(criarPainelCentral(), BorderLayout.CENTER);
        janela.add(criarRodape(), BorderLayout.SOUTH);
        if (janela.getContentPane() instanceof JComponent) {
            ((JComponent) janela.getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        }
    }

    public void exibir() {
        janela.setSize(1020, 760);
        janela.setLocationRelativeTo(null);
        janela.setVisible(true);
        campoPesquisa.requestFocusInWindow();
    }

    public Frame obterJanela() {
        return janela;
    }

    public void definirLojas(List<Loja> lojas) {
        ajustandoLojas = true;
        modeloLoja.removeAllElements();
        if (lojas != null) {
            for (Loja loja : lojas) {
                modeloLoja.addElement(loja);
            }
        }
        ajustandoLojas = false;
        if (modeloLoja.getSize() > 0) {
            comboLoja.setSelectedIndex(0);
        }
        habilitarConsulta(modeloLoja.getSize() > 0);
    }

    public Loja obterLojaSelecionada() {
        return (Loja) comboLoja.getSelectedItem();
    }

    public void adicionarListenerLoja(ActionListener listener) {
        comboLoja.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent evento) {
                if (!ajustandoLojas) {
                    listener.actionPerformed(evento);
                }
            }
        });
    }

    public String obterTextoPesquisa() {
        return campoPesquisa.getText();
    }

    public void adicionarListenerPesquisa(ActionListener listener) {
        campoPesquisa.addActionListener(listener);
    }

    public void adicionarListenerLupa(ActionListener listener) {
        botaoLupa.addActionListener(listener);
    }

    public void adicionarListenerItem(ActionListener listener) {
        botaoLancarItem.addActionListener(listener);
        campoQuantidade.addActionListener(listener);
    }

    public void adicionarListenerPedido(ActionListener listener) {
        botaoLancarPedido.addActionListener(listener);
    }

    public void mostrarProduto(ProdutoLoja produto) {
        if (produto == null) {
            rotuloProduto.setText("Nenhum produto selecionado.");
            definirQuantidadeFracionada(false);
            rotuloQuantidade.setText("Selecione um produto para informar a quantidade.");
            return;
        }
        rotuloProduto.setText(produto.getId() + " - " + produto.getDescricao()
                + " | " + produto.getUnidade()
                + " | " + formatarMoeda(produto.getPreco())
                + " | Estoque: " + formatarNumero(produto.getEstoque()));
        definirQuantidadeFracionada(produto.porQuilo());
        if (produto.porQuilo()) {
            rotuloQuantidade.setText("Unidade KG: a quantidade pode ser fracionada.");
        } else {
            rotuloQuantidade.setText("Unidade " + produto.getUnidade() + ": informe uma quantidade inteira.");
        }
        campoQuantidade.requestFocusInWindow();
    }

    public String obterQuantidadeTexto() {
        return campoQuantidade.getText();
    }

    public void limparFormulario() {
        campoPesquisa.setText("");
        campoQuantidade.setText("");
        mostrarProduto(null);
        campoPesquisa.requestFocusInWindow();
    }

    public void habilitarConsulta(boolean habilitado) {
        comboLoja.setEnabled(habilitado);
        campoPesquisa.setEnabled(habilitado);
        botaoLupa.setEnabled(habilitado);
        campoQuantidade.setEnabled(habilitado);
        botaoLancarItem.setEnabled(habilitado);
        botaoLancarPedido.setEnabled(habilitado);
    }

    public void habilitarEnvio(boolean habilitado) {
        campoPesquisa.setEnabled(habilitado);
        botaoLupa.setEnabled(habilitado);
        campoQuantidade.setEnabled(habilitado);
        comboLoja.setEnabled(habilitado);
        botaoLancarItem.setEnabled(habilitado);
        botaoLancarPedido.setEnabled(habilitado);
        botaoLancarPedido.setText(habilitado ? "Lançar pedido" : "Lançando...");
    }

    public void adicionarItem(String id, String descricao, String unidade, String quantidade, String preco) {
        modeloItens.addRow(new Object[] {id, descricao, unidade, quantidade, preco});
        int linha = modeloItens.getRowCount() - 1;
        tabelaItens.scrollRectToVisible(tabelaItens.getCellRect(linha, 0, true));
    }

    public void limparItens() {
        modeloItens.setRowCount(0);
    }

    public void adicionarPedido(String id, String dataLancamento, String loja, String itens, String status) {
        modeloPedidos.addRow(new Object[] {id, dataLancamento, loja, itens, status});
        int linha = modeloPedidos.getRowCount() - 1;
        tabelaPedidos.scrollRectToVisible(tabelaPedidos.getCellRect(linha, 0, true));
    }

    public void atualizarStatus(String id, String status) {
        int colunaStatus = modeloPedidos.getColumnCount() - 1;
        for (int linha = 0; linha < modeloPedidos.getRowCount(); linha++) {
            Object valor = modeloPedidos.getValueAt(linha, 0);
            if (id.equals(valor)) {
                modeloPedidos.setValueAt(status, linha, colunaStatus);
                return;
            }
        }
    }

    public void mostrarErro(String mensagem) {
        rotuloMensagem.setText(mensagem);
        JOptionPane.showMessageDialog(janela, mensagem, "Atenção",
                JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarAlerta(String titulo, String mensagem) {
        rotuloMensagem.setText(mensagem);
        JOptionPane.showMessageDialog(janela, mensagem, titulo, JOptionPane.WARNING_MESSAGE);
    }

    public void mostrarAviso(String mensagem) {
        rotuloMensagem.setText(mensagem);
    }

    private void definirQuantidadeFracionada(boolean fracionada) {
        filtroQuantidade.setFracionada(fracionada);
        String texto = campoQuantidade.getText().trim();
        if (!fracionada && (texto.indexOf(',') >= 0 || texto.indexOf('.') >= 0)) {
            campoQuantidade.setText("");
        }
    }

    private JPanel criarFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Novo pedido"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formulario.add(new JLabel("Loja:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formulario.add(comboLoja, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formulario.add(new JLabel("Pesquisa:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formulario.add(criarCampoPesquisa(), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        formulario.add(rotuloProduto, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        formulario.add(new JLabel("Quantidade:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.NONE;
        formulario.add(campoQuantidade, gbc);

        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formulario.add(rotuloQuantidade, gbc);

        gbc.gridy = 5;
        gbc.fill = GridBagConstraints.NONE;
        formulario.add(botaoLancarItem, gbc);
        return formulario;
    }

    private JPanel criarCampoPesquisa() {
        JPanel painel = new JPanel(new BorderLayout(6, 0));
        painel.add(campoPesquisa, BorderLayout.CENTER);
        painel.add(botaoLupa, BorderLayout.EAST);
        return painel;
    }

    private JSplitPane criarPainelCentral() {
        JScrollPane itens = new JScrollPane(tabelaItens);
        itens.setBorder(BorderFactory.createTitledBorder("Itens do pedido"));
        JPanel painelItens = new JPanel(new BorderLayout(0, 8));
        painelItens.add(itens, BorderLayout.CENTER);
        JPanel acoes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
        acoes.add(botaoLancarPedido);
        painelItens.add(acoes, BorderLayout.SOUTH);

        JScrollPane pedidos = new JScrollPane(tabelaPedidos);
        pedidos.setBorder(BorderFactory.createTitledBorder("Pedidos lançados"));

        JSplitPane divisao = new JSplitPane(JSplitPane.VERTICAL_SPLIT, painelItens, pedidos);
        divisao.setResizeWeight(0.45);
        divisao.setBorder(BorderFactory.createEmptyBorder());
        return divisao;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 4));
        rodape.add(rotuloMensagem, BorderLayout.CENTER);
        return rodape;
    }

    private String formatarMoeda(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        DecimalFormat formato = new DecimalFormat("#,##0.00");
        formato.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(new Locale("pt", "BR")));
        return "R$ " + formato.format(valor);
    }

    private String formatarNumero(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        return valor.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    private static class FiltroQuantidade extends DocumentFilter {

        private boolean fracionada;

        void setFracionada(boolean fracionada) {
            this.fracionada = fracionada;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String texto, AttributeSet attrs)
                throws BadLocationException {
            if (aceita(fb, offset, 0, texto)) {
                super.insertString(fb, offset, texto, attrs);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String texto, AttributeSet attrs)
                throws BadLocationException {
            if (aceita(fb, offset, length, texto)) {
                super.replace(fb, offset, length, texto, attrs);
            }
        }

        private boolean aceita(FilterBypass fb, int offset, int length, String texto) throws BadLocationException {
            String atual = fb.getDocument().getText(0, fb.getDocument().getLength());
            String novoTexto = texto == null ? "" : texto;
            String futuro = atual.substring(0, offset) + novoTexto + atual.substring(offset + length);
            if (futuro.isEmpty()) {
                return true;
            }
            if (fracionada) {
                return futuro.matches("\\d*([,.]\\d*)?");
            }
            return futuro.matches("\\d*");
        }
    }
}
