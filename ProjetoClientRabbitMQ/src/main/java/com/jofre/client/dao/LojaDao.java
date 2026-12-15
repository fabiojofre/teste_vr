package com.jofre.client.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.jofre.client.config.ConfiguracaoBanco;
import com.jofre.client.exception.ErroBancoException;
import com.jofre.client.model.Loja;

public class LojaDao {

    private static final String SQL_LOJAS =
            "select l.id, l.descricao from loja l where l.id_situacaocadastro = 1 order by id";

    private final ConfiguracaoBanco configuracao;

    public LojaDao(ConfiguracaoBanco configuracao) {
        this.configuracao = configuracao;
    }

    public List<Loja> listar() {
        List<Loja> lojas = new ArrayList<Loja>();
        try (Connection conexao = ConexaoBanco.abrir(configuracao);
                PreparedStatement comando = conexao.prepareStatement(SQL_LOJAS);
                ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                lojas.add(new Loja(resultado.getLong("id"), resultado.getString("descricao")));
            }
            return lojas;
        } catch (SQLException ex) {
            throw new ErroBancoException("Não foi possível listar as lojas. " + ex.getMessage(), ex);
        }
    }
}
