package com.jofre.client;

import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.jofre.client.controller.PedidoController;
import com.jofre.client.service.PedidoHttpService;
import com.jofre.client.view.PedidoView;

public class AplicacaoCliente {

    private static final Logger LOGGER = Logger.getLogger(AplicacaoCliente.class.getName());
    private static final String URL_BACKEND = System.getProperty("backend.url", "http://localhost:8080");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                aplicarAparenciaDoSistema();
                PedidoView view = new PedidoView();
                PedidoHttpService service = new PedidoHttpService(URL_BACKEND);
                PedidoController controller = new PedidoController(view, service);
                view.exibir();
                controller.iniciar();
            }
        });
    }

    private static void aplicarAparenciaDoSistema() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            LOGGER.log(Level.FINE, "Look and feel do sistema indisponivel", ex);
        }
    }
}
