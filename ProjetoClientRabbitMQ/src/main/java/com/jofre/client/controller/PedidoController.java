package com.jofre.client.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

import com.jofre.client.config.ConfiguracaoBanco;
import com.jofre.client.dao.LojaDao;
import com.jofre.client.dao.ProdutoDao;
import com.jofre.client.exception.ErroBancoException;
import com.jofre.client.exception.ErroComunicacaoException;
import com.jofre.client.exception.PedidoNaoEncontradoException;
import com.jofre.client.model.ItemPedido;
import com.jofre.client.model.Loja;
import com.jofre.client.model.Pedido;
import com.jofre.client.model.PedidoAcompanhamento;
import com.jofre.client.model.ProdutoLoja;
import com.jofre.client.model.StatusConsulta;
import com.jofre.client.service.PedidoHttpService;
import com.jofre.client.view.ConsultaProdutoDialog;
import com.jofre.client.view.PedidoView;

public class PedidoController {

    private static final int INTERVALO_CONSULTA_MS = 4000;

    private static final DateTimeFormatter DATA_LANCAMENTO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final PedidoView view;
    private final PedidoHttpService pedidoHttpService;
    private final List<PedidoAcompanhamento> pedidos;
    private final AtomicBoolean consultando;
    private final Timer timer;
    private LojaDao lojaDao;
    private ProdutoDao produtoDao;
    private ProdutoLoja produtoSelecionado;
    private final List<ItemPedido> itens;

    public PedidoController(PedidoView view, PedidoHttpService pedidoHttpService) {
        this.view = view;
        this.pedidoHttpService = pedidoHttpService;
        this.pedidos = new ArrayList<PedidoAcompanhamento>();
        this.itens = new ArrayList<ItemPedido>();
        this.consultando = new AtomicBoolean(false);
        this.view.adicionarListenerItem(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                lancarItem();
            }
        });
        this.view.adicionarListenerPedido(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                lancarPedido();
            }
        });
        this.view.adicionarListenerPesquisa(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                pesquisarPorCodigo();
            }
        });
        this.view.adicionarListenerLupa(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                abrirConsultaDescricao();
            }
        });
        this.view.adicionarListenerLoja(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                if (!itens.isEmpty()) {
                    itens.clear();
                    view.limparItens();
                    view.mostrarAviso("A troca de loja descartou os itens ainda não lançados.");
                }
                produtoSelecionado = null;
                view.limparFormulario();
            }
        });
        this.timer = new Timer(INTERVALO_CONSULTA_MS, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                consultarPendentes();
            }
        });
        this.timer.setInitialDelay(3000);
        this.timer.start();
    }

    public void iniciar() {
        if (!ConfiguracaoBanco.arquivoExiste()) {
            view.habilitarConsulta(false);
            view.mostrarAlerta("Configuração do banco",
                    "É preciso que o arquivo de configuração esteja em " + ConfiguracaoBanco.CAMINHO_ARQUIVO + ".");
            return;
        }
        try {
            ConfiguracaoBanco configuracao = ConfiguracaoBanco.carregar();
            lojaDao = new LojaDao(configuracao);
            produtoDao = new ProdutoDao(configuracao);
        } catch (ErroBancoException ex) {
            view.habilitarConsulta(false);
            view.mostrarAlerta("Configuração do banco", ex.getMessage());
            return;
        }
        carregarLojas();
    }

    private void carregarLojas() {
        new SwingWorker<List<Loja>, Void>() {
            @Override
            protected List<Loja> doInBackground() {
                return lojaDao.listar();
            }

            @Override
            protected void done() {
                try {
                    List<Loja> lojas = get();
                    view.definirLojas(lojas);
                    if (lojas.isEmpty()) {
                        view.mostrarAviso("Nenhuma loja ativa encontrada.");
                    } else {
                        view.mostrarAviso("Selecione a loja e pesquise o produto pelo id ou código de barras.");
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    view.habilitarConsulta(false);
                    view.mostrarAlerta("Banco de dados", mensagemDaCausa(ex));
                }
            }
        }.execute();
    }

    private void pesquisarPorCodigo() {
        final Loja loja = view.obterLojaSelecionada();
        final String termo = view.obterTextoPesquisa().trim();
        if (loja == null) {
            view.mostrarAlerta("Pesquisa", "Selecione a loja.");
            return;
        }
        if (termo.isEmpty()) {
            view.mostrarAlerta("Pesquisa", "Informe o id ou o código de barras do produto.");
            return;
        }
        new SwingWorker<List<ProdutoLoja>, Void>() {
            @Override
            protected List<ProdutoLoja> doInBackground() {
                return produtoDao.buscarPorIdOuCodigoBarras(loja.getId(), termo);
            }

            @Override
            protected void done() {
                try {
                    List<ProdutoLoja> encontrados = get();
                    if (encontrados.isEmpty()) {
                        view.mostrarAlerta("Pesquisa", "Nenhum produto encontrado para o id ou código de barras informado.");
                        return;
                    }
                    ProdutoLoja unico = escolherUnico(encontrados, termo);
                    if (unico != null) {
                        selecionarProduto(unico);
                        return;
                    }
                    abrirDialogo(termo, encontrados);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    view.mostrarAlerta("Pesquisa", mensagemDaCausa(ex));
                }
            }
        }.execute();
    }

    private void abrirConsultaDescricao() {
        final Loja loja = view.obterLojaSelecionada();
        if (loja == null) {
            view.mostrarAlerta("Pesquisa", "Selecione a loja.");
            return;
        }
        abrirDialogo(view.obterTextoPesquisa().trim(), null);
    }

    private void abrirDialogo(String texto, List<ProdutoLoja> resultados) {
        final Loja loja = view.obterLojaSelecionada();
        ConsultaProdutoDialog dialogo = new ConsultaProdutoDialog(view.obterJanela(), texto, resultados,
                new ConsultaProdutoDialog.Buscador() {
                    @Override
                    public List<ProdutoLoja> buscar(String descricao) {
                        return produtoDao.buscarPorDescricao(loja.getId(), descricao);
                    }
                });
        ProdutoLoja produto = dialogo.exibir();
        if (produto != null) {
            selecionarProduto(produto);
        }
    }

    private void selecionarProduto(ProdutoLoja produto) {
        produtoSelecionado = produto;
        view.mostrarProduto(produto);
    }

    private ProdutoLoja escolherUnico(List<ProdutoLoja> encontrados, String termo) {
        if (encontrados.size() == 1) {
            return encontrados.get(0);
        }
        ProdutoLoja codigo = null;
        int quantidade = 0;
        for (ProdutoLoja produto : encontrados) {
            if (produto.getCodigoBarras() != null && termo.equals(produto.getCodigoBarras().trim())) {
                codigo = produto;
                quantidade++;
            }
        }
        if (quantidade == 1) {
            return codigo;
        }
        return null;
    }

    private void lancarItem() {
        if (produtoSelecionado == null) {
            view.mostrarErro("Pesquise e selecione o produto antes de lançar o item.");
            return;
        }
        String quantidadeTexto = view.obterQuantidadeTexto().trim();
        if (quantidadeTexto.isEmpty()) {
            view.mostrarErro("Informe a quantidade.");
            return;
        }
        BigDecimal quantidade = interpretarQuantidade(quantidadeTexto, produtoSelecionado.porQuilo());
        if (quantidade == null) {
            return;
        }
        ItemPedido item = new ItemPedido(Long.valueOf(produtoSelecionado.getId()), produtoSelecionado.getDescricao(),
                produtoSelecionado.getCodigoBarras(), produtoSelecionado.getUnidade(), quantidade,
                produtoSelecionado.getPreco());
        itens.add(item);
        view.adicionarItem(String.valueOf(produtoSelecionado.getId()), produtoSelecionado.getDescricao(),
                produtoSelecionado.getUnidade(), formatarQuantidade(quantidade), formatarPreco(produtoSelecionado.getPreco()));
        produtoSelecionado = null;
        view.limparFormulario();
        view.mostrarAviso("Item lançado. Lance outros itens ou lance o pedido.");
    }

    private void lancarPedido() {
        if (itens.isEmpty()) {
            view.mostrarErro("Lance ao menos um item antes de lançar o pedido.");
            return;
        }
        Loja loja = view.obterLojaSelecionada();
        if (loja == null) {
            view.mostrarErro("Selecione a loja do pedido.");
            return;
        }
        final LocalDateTime dataLancamento = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        final Pedido pedido = new Pedido(UUID.randomUUID(), resumoItens(itens), new BigDecimal(itens.size()),
                dataLancamento);
        pedido.setIdLoja(Long.valueOf(loja.getId()));
        pedido.setLoja(loja.getDescricao());
        pedido.setItens(new ArrayList<ItemPedido>(itens));
        view.habilitarEnvio(false);

        new SwingWorker<UUID, Void>() {
            @Override
            protected UUID doInBackground() {
                return pedidoHttpService.enviar(pedido);
            }

            @Override
            protected void done() {
                boolean enviado = false;
                try {
                    UUID id = get();
                    registrarEnviado(pedido, id, dataLancamento);
                    enviado = true;
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    view.mostrarErro("O lançamento do pedido foi interrompido.");
                } catch (ExecutionException ex) {
                    view.mostrarErro(mensagemDaCausa(ex));
                } finally {
                    view.habilitarEnvio(true);
                }
                if (enviado) {
                    itens.clear();
                    produtoSelecionado = null;
                    view.limparItens();
                    view.limparFormulario();
                    view.mostrarAviso("Pedido lançado. Aguardando processamento.");
                }
            }
        }.execute();
    }

    private BigDecimal interpretarQuantidade(String texto, boolean quilo) {
        String normalizado = texto.trim().replace(',', '.');
        if (quilo) {
            if (!normalizado.matches("\\d+(\\.\\d+)?")) {
                view.mostrarErro("Para produto em KG, informe uma quantidade maior que zero. Exemplo: 0,350.");
                return null;
            }
        } else if (!normalizado.matches("\\d+")) {
            view.mostrarErro("Este produto não é de KG. Informe uma quantidade inteira.");
            return null;
        }
        BigDecimal quantidade = new BigDecimal(normalizado);
        if (quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            view.mostrarErro("A quantidade deve ser maior que zero.");
            return null;
        }
        quantidade = quantidade.stripTrailingZeros();
        if (quantidade.scale() < 0) {
            quantidade = quantidade.setScale(0);
        }
        return quantidade;
    }

    private void registrarEnviado(Pedido pedido, UUID id, LocalDateTime dataLancamento) {
        String resumo = resumoItens(pedido.getItens());
        PedidoAcompanhamento acompanhamento = new PedidoAcompanhamento(id, dataLancamento, pedido.getLoja(), resumo);
        pedidos.add(acompanhamento);
        view.adicionarPedido(id.toString(), dataLancamento.format(DATA_LANCAMENTO), pedido.getLoja(), resumo,
                PedidoAcompanhamento.STATUS_AGUARDANDO);
    }

    private String resumoItens(List<ItemPedido> lancados) {
        StringBuilder resumo = new StringBuilder();
        for (ItemPedido item : lancados) {
            if (resumo.length() > 0) {
                resumo.append(", ");
            }
            resumo.append(item.getDescricao());
            if (resumo.length() > 80) {
                resumo.append("...");
                break;
            }
        }
        return lancados.size() + " item(ns): " + resumo.toString();
    }

    private String formatarQuantidade(BigDecimal quantidade) {
        return quantidade.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    private String formatarPreco(BigDecimal preco) {
        if (preco == null) {
            return "";
        }
        return preco.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    private void consultarPendentes() {
        if (!consultando.compareAndSet(false, true)) {
            return;
        }
        final List<UUID> pendentes = new ArrayList<UUID>();
        for (PedidoAcompanhamento pedido : pedidos) {
            if (pedido.aguardandoProcesso()) {
                pendentes.add(pedido.getId());
            }
        }
        if (pendentes.isEmpty()) {
            consultando.set(false);
            return;
        }

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                for (UUID id : pendentes) {
                    final UUID idPedido = id;
                    try {
                        final StatusConsulta consulta = pedidoHttpService.consultarStatus(idPedido);
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                aplicarConsulta(idPedido, consulta);
                            }
                        });
                    } catch (final PedidoNaoEncontradoException ex) {
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                finalizar(idPedido, "FALHA - " + ex.getMessage());
                            }
                        });
                    } catch (final ErroComunicacaoException ex) {
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                view.mostrarAviso(ex.getMessage());
                            }
                        });
                        break;
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                consultando.set(false);
            }
        }.execute();
    }

    private void aplicarConsulta(UUID id, StatusConsulta consulta) {
        if (consulta == null || consulta.getStatus() == null) {
            return;
        }
        String status = consulta.getStatus();
        if ("SUCESSO".equalsIgnoreCase(status)) {
            finalizar(id, "SUCESSO");
            return;
        }
        if ("FALHA".equalsIgnoreCase(status)) {
            String texto = "FALHA";
            if (consulta.getMensagemErro() != null && !consulta.getMensagemErro().trim().isEmpty()) {
                texto = "FALHA - " + consulta.getMensagemErro();
            }
            finalizar(id, texto);
            return;
        }
        PedidoAcompanhamento pedido = buscar(id);
        if (pedido != null && pedido.aguardandoProcesso()) {
            pedido.definirStatus(status, false);
            view.atualizarStatus(id.toString(), status);
        }
    }

    private void finalizar(UUID id, String status) {
        PedidoAcompanhamento pedido = buscar(id);
        if (pedido == null || !pedido.aguardandoProcesso()) {
            return;
        }
        pedido.definirStatus(status, true);
        view.atualizarStatus(id.toString(), status);
    }

    private PedidoAcompanhamento buscar(UUID id) {
        for (PedidoAcompanhamento pedido : pedidos) {
            if (pedido.getId().equals(id)) {
                return pedido;
            }
        }
        return null;
    }

    private String mensagemDaCausa(ExecutionException ex) {
        Throwable causa = ex.getCause();
        if (causa != null && causa.getMessage() != null && !causa.getMessage().trim().isEmpty()) {
            return causa.getMessage();
        }
        return "Não foi possível concluir a operação.";
    }
}
