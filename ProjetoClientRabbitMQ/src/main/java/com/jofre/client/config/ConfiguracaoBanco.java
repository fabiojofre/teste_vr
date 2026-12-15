package com.jofre.client.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import com.jofre.client.exception.ErroBancoException;

public class ConfiguracaoBanco {

    public static final String CAMINHO_ARQUIVO = "C:\\vr\\vr.properties";

    private final String ip;
    private final int porta;
    private final String nome;
    private final String usuario;
    private final String senha;

    public ConfiguracaoBanco(String ip, int porta, String nome, String usuario, String senha) {
        this.ip = ip;
        this.porta = porta;
        this.nome = nome;
        this.usuario = usuario;
        this.senha = senha;
    }

    public static boolean arquivoExiste() {
        return new File(CAMINHO_ARQUIVO).isFile();
    }

    public static ConfiguracaoBanco carregar() {
        if (!arquivoExiste()) {
            throw new ErroBancoException(
                    "É preciso que o arquivo de configuração esteja em " + CAMINHO_ARQUIVO + ".");
        }
        Properties propriedades = new Properties();
        try (InputStreamReader leitor = new InputStreamReader(new FileInputStream(CAMINHO_ARQUIVO),
                StandardCharsets.UTF_8)) {
            propriedades.load(leitor);
        } catch (IOException ex) {
            throw new ErroBancoException("Não foi possível ler o arquivo " + CAMINHO_ARQUIVO + ".", ex);
        }

        String ip = valor(propriedades, "database.ip");
        String portaTexto = valor(propriedades, "database.porta");
        String nome = valor(propriedades, "database.nome");
        String usuario = valor(propriedades, "database.usuario");
        String senha = propriedades.getProperty("database.senha");
        if (ip.isEmpty() || portaTexto.isEmpty() || nome.isEmpty() || usuario.isEmpty() || senha == null) {
            throw new ErroBancoException(
                    "O arquivo " + CAMINHO_ARQUIVO + " não possui as credenciais do banco de dados.");
        }
        int porta;
        try {
            porta = Integer.parseInt(portaTexto);
        } catch (NumberFormatException ex) {
            throw new ErroBancoException("A porta do banco no arquivo " + CAMINHO_ARQUIVO + " é inválida.");
        }
        return new ConfiguracaoBanco(ip, porta, nome, usuario, senha.trim());
    }

    public String getUrl() {
        return "jdbc:postgresql://" + ip + ":" + porta + "/" + nome;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getSenha() {
        return senha;
    }

    private static String valor(Properties propriedades, String chave) {
        String valor = propriedades.getProperty(chave);
        return valor == null ? "" : valor.trim();
    }
}
