package com.jofre.client.controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

import com.jofre.client.exception.ErroComunicacaoException;
import com.jofre.client.exception.PedidoNaoEncontradoException;
import com.jofre.client.model.Pedido;
import com.jofre.client.model.PedidoAcompanhamento;
import com.jofre.client.model.StatusConsulta;
import com.jofre.client.service.PedidoHttpService;
import com.jofre.client.view.PedidoView;

public class PedidoController {

    private static final int INTERVALO_CONSULTA_MS = 4000;

    private final PedidoView view;
    private final PedidoHttpService pedidoHttpService;
    private final List<PedidoAcompanhamento> pedidos;
    private final AtomicBoolean consultando;
    private final Timer timer;

    public PedidoController(PedidoView view, PedidoHttpService pedidoHttpService) {
        this.view = view;
        this.pedidoHttpService = pedidoHttpService;
        this.pedidos = new ArrayList<PedidoAcompanhamento>();
        this.consultando = new AtomicBoolean(false);
        this.view.adicionarListenerEnvio(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent evento) {
                enviar();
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

    private void enviar() {
        String produto = view.obterProduto().trim();
        String quantidadeTexto = view.obterQuantidadeTexto().trim();
        String erro = validar(produto, quantidadeTexto);
        if (erro != null) {
            view.mostrarErro(erro);
            return;
        }

        final Pedido pedido = new Pedido(
                UUID.randomUUID(), produto, Integer.parseInt(quantidadeTexto), java.time.LocalDateTime.now());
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
                    registrarEnviado(pedido, id);
                    enviado = true;
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    view.mostrarErro("O envio do pedido foi interrompido.");
                } catch (ExecutionException ex) {
                    view.mostrarErro(mensagemDaCausa(ex));
                } finally {
                    view.habilitarEnvio(true);
                }
                if (enviado) {
                    view.limparFormulario();
                    view.mostrarAviso("Pedido enviado. Aguardando processamento.");
                }
            }
        }.execute();
    }

    private void registrarEnviado(Pedido pedido, UUID id) {
        PedidoAcompanhamento acompanhamento = new PedidoAcompanhamento(id, pedido.getProduto(), pedido.getQuantidade());
        pedidos.add(acompanhamento);
        view.adicionarPedido(id.toString(), pedido.getProduto(), pedido.getQuantidade(),
                PedidoAcompanhamento.STATUS_AGUARDANDO);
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

    private String validar(String produto, String quantidadeTexto) {
        StringBuilder erros = new StringBuilder();
        if (produto.isEmpty()) {
            erros.append("Informe o produto.\n");
        }
        if (quantidadeTexto.isEmpty()) {
            erros.append("Informe a quantidade.\n");
        } else {
            try {
                int quantidade = Integer.parseInt(quantidadeTexto);
                if (quantidade <= 0) {
                    erros.append("A quantidade deve ser maior que zero.\n");
                }
            } catch (NumberFormatException ex) {
                erros.append("Informe uma quantidade inteira válida.\n");
            }
        }
        if (erros.length() == 0) {
            return null;
        }
        return erros.toString().trim();
    }

    private String mensagemDaCausa(ExecutionException ex) {
        Throwable causa = ex.getCause();
        if (causa != null && causa.getMessage() != null && !causa.getMessage().trim().isEmpty()) {
            return causa.getMessage();
        }
        return "Não foi possível enviar o pedido.";
    }
}
