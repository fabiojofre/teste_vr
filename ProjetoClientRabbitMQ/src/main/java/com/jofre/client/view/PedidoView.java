package com.jofre.client.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class PedidoView {

    private final JFrame janela;
    private final JTextField campoProduto;
    private final JTextField campoQuantidade;
    private final JButton botaoEnviar;
    private final JLabel rotuloMensagem;
    private final DefaultTableModel modeloTabela;
    private final JTable tabela;

    public PedidoView() {
        janela = new JFrame("Pedidos");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setMinimumSize(new Dimension(720, 420));

        campoProduto = new JTextField(28);
        campoQuantidade = new JTextField(10);
        botaoEnviar = new JButton("Enviar Pedido");
        rotuloMensagem = new JLabel("Informe o produto e a quantidade para enviar um pedido.");

        modeloTabela = new DefaultTableModel(new Object[] {"Id", "Produto", "Quantidade", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(24);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(260);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(280);

        janela.setLayout(new BorderLayout(8, 8));
        janela.add(criarFormulario(), BorderLayout.NORTH);
        janela.add(criarPainelPedidos(), BorderLayout.CENTER);
        janela.add(criarRodape(), BorderLayout.SOUTH);
        if (janela.getContentPane() instanceof JComponent) {
            ((JComponent) janela.getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        }
    }

    public void exibir() {
        janela.setSize(820, 480);
        janela.setLocationRelativeTo(null);
        janela.getRootPane().setDefaultButton(botaoEnviar);
        janela.setVisible(true);
        campoProduto.requestFocusInWindow();
    }

    public void adicionarListenerEnvio(ActionListener listener) {
        botaoEnviar.addActionListener(listener);
    }

    public String obterProduto() {
        return campoProduto.getText();
    }

    public String obterQuantidadeTexto() {
        return campoQuantidade.getText();
    }

    public void limparFormulario() {
        campoProduto.setText("");
        campoQuantidade.setText("");
        campoProduto.requestFocusInWindow();
    }

    public void habilitarEnvio(boolean habilitado) {
        botaoEnviar.setEnabled(habilitado);
        campoProduto.setEnabled(habilitado);
        campoQuantidade.setEnabled(habilitado);
        botaoEnviar.setText(habilitado ? "Enviar Pedido" : "Enviando...");
    }

    public void adicionarPedido(String id, String produto, int quantidade, String status) {
        modeloTabela.addRow(new Object[] {id, produto, Integer.valueOf(quantidade), status});
        int linha = modeloTabela.getRowCount() - 1;
        tabela.scrollRectToVisible(tabela.getCellRect(linha, 0, true));
    }

    public void atualizarStatus(String id, String status) {
        for (int linha = 0; linha < modeloTabela.getRowCount(); linha++) {
            Object valor = modeloTabela.getValueAt(linha, 0);
            if (id.equals(valor)) {
                modeloTabela.setValueAt(status, linha, 3);
                return;
            }
        }
    }

    public void mostrarErro(String mensagem) {
        rotuloMensagem.setText(mensagem);
        JOptionPane.showMessageDialog(janela, mensagem, "Não foi possível enviar o pedido",
                JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarAviso(String mensagem) {
        rotuloMensagem.setText(mensagem);
    }

    private JPanel criarFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Novo pedido"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formulario.add(new JLabel("Produto:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        formulario.add(campoProduto, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        formulario.add(new JLabel("Quantidade:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        formulario.add(campoQuantidade, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        formulario.add(botaoEnviar, gbc);
        return formulario;
    }

    private JScrollPane criarPainelPedidos() {
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createTitledBorder("Pedidos enviados"));
        return rolagem;
    }

    private JPanel criarRodape() {
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 4));
        rodape.add(rotuloMensagem, BorderLayout.CENTER);
        return rodape;
    }
}
