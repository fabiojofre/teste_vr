package com.jofre.client.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.jofre.client.exception.ErroComunicacaoException;
import com.jofre.client.exception.PedidoNaoEncontradoException;
import com.jofre.client.model.Pedido;
import com.jofre.client.model.RespostaErro;
import com.jofre.client.model.RespostaPedidoAceito;
import com.jofre.client.model.StatusConsulta;

public class PedidoHttpService {

    private static final Logger LOGGER = Logger.getLogger(PedidoHttpService.class.getName());

    private final String urlBase;
    private final ObjectMapper mapper;

    public PedidoHttpService(String urlBase) {
        this.urlBase = removerBarraFinal(urlBase);
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }

    public UUID enviar(Pedido pedido) {
        HttpURLConnection conexao = null;
        try {
            conexao = abrir("POST", this.urlBase + "/api/pedidos");
            escreverCorpo(conexao, mapper.writeValueAsBytes(pedido));
            int codigo = conexao.getResponseCode();
            String corpo = lerCorpo(conexao, codigo >= 400);
            if (codigo == HttpURLConnection.HTTP_ACCEPTED) {
                RespostaPedidoAceito resposta = mapper.readValue(corpo, RespostaPedidoAceito.class);
                if (resposta.getId() == null) {
                    throw new ErroComunicacaoException("O servidor não retornou o id do pedido.");
                }
                return resposta.getId();
            }
            throw new ErroComunicacaoException(mensagemHttp(codigo, corpo));
        } catch (ErroComunicacaoException ex) {
            throw ex;
        } catch (IOException ex) {
            LOGGER.log(Level.WARNING, "Falha ao enviar pedido", ex);
            throw new ErroComunicacaoException(
                    "Não foi possível conectar ao servidor. Verifique se o backend está em execução.", ex);
        } finally {
            if (conexao != null) {
                conexao.disconnect();
            }
        }
    }

    public StatusConsulta consultarStatus(UUID id) {
        HttpURLConnection conexao = null;
        try {
            conexao = abrir("GET", this.urlBase + "/api/pedidos/status/" + id);
            int codigo = conexao.getResponseCode();
            String corpo = lerCorpo(conexao, codigo >= 400);
            if (codigo == HttpURLConnection.HTTP_OK) {
                return mapper.readValue(corpo, StatusConsulta.class);
            }
            if (codigo == HttpURLConnection.HTTP_NOT_FOUND) {
                throw new PedidoNaoEncontradoException(mensagemHttp(codigo, corpo));
            }
            throw new ErroComunicacaoException(mensagemHttp(codigo, corpo));
        } catch (ErroComunicacaoException ex) {
            throw ex;
        } catch (IOException ex) {
            LOGGER.log(Level.WARNING, "Falha ao consultar status do pedido " + id, ex);
            throw new ErroComunicacaoException(
                    "Não foi possível consultar o status. O servidor pode estar offline.", ex);
        } finally {
            if (conexao != null) {
                conexao.disconnect();
            }
        }
    }

    private HttpURLConnection abrir(String metodo, String endereco) throws IOException {
        HttpURLConnection conexao = (HttpURLConnection) new URL(endereco).openConnection();
        conexao.setRequestMethod(metodo);
        conexao.setConnectTimeout(5000);
        conexao.setReadTimeout(15000);
        conexao.setRequestProperty("Accept", "application/json");
        if ("POST".equals(metodo)) {
            conexao.setDoOutput(true);
            conexao.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        }
        return conexao;
    }

    private void escreverCorpo(HttpURLConnection conexao, byte[] corpo) throws IOException {
        OutputStream saida = conexao.getOutputStream();
        try {
            saida.write(corpo);
        } finally {
            saida.close();
        }
    }

    private String lerCorpo(HttpURLConnection conexao, boolean erro) throws IOException {
        InputStream stream = erro ? conexao.getErrorStream() : conexao.getInputStream();
        if (stream == null) {
            return "";
        }
        BufferedReader leitor = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        try {
            StringBuilder texto = new StringBuilder();
            String linha;
            while ((linha = leitor.readLine()) != null) {
                texto.append(linha);
            }
            return texto.toString();
        } finally {
            leitor.close();
        }
    }

    private String mensagemHttp(int codigo, String corpo) {
        if (corpo != null && corpo.contains("mensagem")) {
            try {
                RespostaErro erro = mapper.readValue(corpo, RespostaErro.class);
                if (erro.getMensagem() != null && !erro.getMensagem().trim().isEmpty()) {
                    return erro.getMensagem();
                }
            } catch (IOException ex) {
                LOGGER.log(Level.FINE, "Corpo de erro nao era JSON", ex);
            }
        }
        if (codigo == HttpURLConnection.HTTP_BAD_REQUEST) {
            return "Os dados do pedido são inválidos.";
        }
        if (codigo == HttpURLConnection.HTTP_NOT_FOUND) {
            return "Pedido não encontrado.";
        }
        if (codigo == HttpURLConnection.HTTP_UNAVAILABLE) {
            return "O servidor não conseguiu publicar o pedido na fila.";
        }
        return "O servidor retornou um erro (HTTP " + codigo + ").";
    }

    private String removerBarraFinal(String url) {
        if (url != null && url.endsWith("/")) {
            return url.substring(0, url.length() - 1);
        }
        return url;
    }
}
