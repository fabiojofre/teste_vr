package com.jofre.client.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import com.jofre.client.exception.ErroBancoException;
import com.jofre.client.model.ProdutoLoja;

public class ConsultaProdutoDialog extends JDialog {

    public interface Buscador {
        List<ProdutoLoja> buscar(String descricao);
    }

    private final Buscador buscador;
    private final JTextField campoDescricao;
    private final JButton botaoBuscar;
    private final JLabel rotulo;
    private final DefaultTableModel modelo;
    private final JTable tabela;
    private final List<ProdutoLoja> produtos;
    private ProdutoLoja selecionado;

    public ConsultaProdutoDialog(Frame pai, String textoInicial, List<ProdutoLoja> resultadosIniciais, Buscador buscador) {
        super(pai, "Consulta de produto", true);
        this.buscador = buscador;
        this.produtos = new ArrayList<ProdutoLoja>();
        this.campoDescricao = new JTextField(textoInicial == null ? "" : textoInicial, 28);
        this.botaoBuscar = new JButton("Buscar");
        this.rotulo = new JLabel(" ");
        this.modelo = new DefaultTableModel(
                new Object[] {"Id", "Descrição", "Código de barras", "Unidade", "Preço", "Estoque"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tabela = new JTable(modelo);
        this.tabela.setRowHeight(22);
        this.tabela.getTableHeader().setReorderingAllowed(false);
        montar();
        if (resultadosIniciais != null && !resultadosIniciais.isEmpty()) {
            preencher(resultadosIniciais);
        }
        setSize(860, 460);
        setLocationRelativeTo(pai);
    }

    public ProdutoLoja exibir() {
        setVisible(true);
        return selecionado;
    }

    private void montar() {
        JPanel topo = new JPanel(new BorderLayout(8, 0));
        topo.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        topo.add(new JLabel("Descrição:"), BorderLayout.WEST);
        topo.add(campoDescricao, BorderLayout.CENTER);
        topo.add(botaoBuscar, BorderLayout.EAST);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        rodape.add(rotulo, BorderLayout.CENTER);
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton selecionar = new JButton("Selecionar");
        JButton cancelar = new JButton("Cancelar");
        acoes.add(selecionar);
        acoes.add(cancelar);
        rodape.add(acoes, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(topo, BorderLayout.NORTH);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setPreferredSize(new Dimension(820, 320));
        add(rolagem, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);

        botaoBuscar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                pesquisar();
            }
        });
        campoDescricao.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                pesquisar();
            }
        });
        selecionar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                confirmarSelecao();
            }
        });
        cancelar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                selecionado = null;
                dispose();
            }
        });
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evento) {
                if (evento.getClickCount() == 2) {
                    confirmarSelecao();
                }
            }
        });
    }

    private void pesquisar() {
        final String descricao = campoDescricao.getText().trim();
        if (descricao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe a descrição do produto.", "Consulta de produto",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        botaoBuscar.setEnabled(false);
        rotulo.setText("Consultando...");
        new SwingWorker<List<ProdutoLoja>, Void>() {
            @Override
            protected List<ProdutoLoja> doInBackground() {
                return buscador.buscar(descricao);
            }

            @Override
            protected void done() {
                botaoBuscar.setEnabled(true);
                try {
                    preencher(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    rotulo.setText("Consulta interrompida.");
                } catch (ExecutionException ex) {
                    Throwable causa = ex.getCause();
                    String mensagem = causa instanceof ErroBancoException ? causa.getMessage()
                            : "Não foi possível consultar os produtos.";
                    rotulo.setText(mensagem);
                    JOptionPane.showMessageDialog(ConsultaProdutoDialog.this, mensagem, "Consulta de produto",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void preencher(List<ProdutoLoja> encontrados) {
        produtos.clear();
        modelo.setRowCount(0);
        if (encontrados != null) {
            produtos.addAll(encontrados);
        }
        for (ProdutoLoja produto : produtos) {
            modelo.addRow(new Object[] {
                    Long.valueOf(produto.getId()),
                    produto.getDescricao(),
                    produto.getCodigoBarras(),
                    produto.getUnidade(),
                    formatarMoeda(produto.getPreco()),
                    formatarNumero(produto.getEstoque())
            });
        }
        if (produtos.isEmpty()) {
            rotulo.setText("Nenhum produto encontrado.");
        } else {
            rotulo.setText(produtos.size() + " produto(s) encontrado(s).");
            tabela.setRowSelectionInterval(0, 0);
        }
    }

    private void confirmarSelecao() {
        int linha = tabela.getSelectedRow();
        if (linha < 0 || linha >= produtos.size()) {
            JOptionPane.showMessageDialog(this, "Selecione um produto da lista.", "Consulta de produto",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        selecionado = produtos.get(linha);
        dispose();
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
}
