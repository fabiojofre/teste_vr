package com.jofre.client.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.jofre.client.config.ConfiguracaoBanco;
import com.jofre.client.exception.ErroBancoException;

public final class ConexaoBanco {

    private ConexaoBanco() {
    }

    public static Connection abrir(ConfiguracaoBanco configuracao) {
        try {
            DriverManager.setLoginTimeout(8);
            return DriverManager.getConnection(configuracao.getUrl(), configuracao.getUsuario(),
                    configuracao.getSenha());
        } catch (SQLException ex) {
            throw new ErroBancoException(
                    "Não foi possível conectar ao PostgreSQL. Verifique se o servidor está em execução ou valide o arquivo vr.properties.", ex);
        }
    }
}
