package com.jofre.client.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.jofre.client.config.ConfiguracaoBanco;
import com.jofre.client.exception.ErroBancoException;
import com.jofre.client.model.ProdutoLoja;

public class ProdutoDao {

    private static final String SQL_BASE =
            "select p.id, p.descricaocompleta as descricao, p2.codigobarras, t.descricao as unidade, "
                    + "p3.precovenda as preco, p3.estoque, p3.id_loja "
                    + "from produto p "
                    + "join produtoautomacao p2 on p.id = p2.id_produto "
                    + "join produtocomplemento p3 on p.id = p3.id_produto "
                    + "join tipoembalagem t on p2.id_tipoembalagem = t.id "
                    + "where p3.id_loja = ? ";

    private static final String SQL_ID_OU_BARRAS = SQL_BASE
            + "and (cast(p.id as varchar) = ? or cast(p2.codigobarras as varchar) = ?) "
            + "order by p.descricaocompleta";

    private static final String SQL_DESCRICAO = SQL_BASE
            + "and upper(p.descricaocompleta) like upper(?) "
            + "order by p.descricaocompleta limit 100";

    private final ConfiguracaoBanco configuracao;

    public ProdutoDao(ConfiguracaoBanco configuracao) {
        this.configuracao = configuracao;
    }

    public List<ProdutoLoja> buscarPorIdOuCodigoBarras(long idLoja, String termo) {
        String codigo = termo == null ? "" : termo.trim();
        try (Connection conexao = ConexaoBanco.abrir(configuracao);
                PreparedStatement comando = conexao.prepareStatement(SQL_ID_OU_BARRAS)) {
            comando.setLong(1, idLoja);
            comando.setString(2, codigo);
            comando.setString(3, codigo);
            return ler(comando);
        } catch (SQLException ex) {
            throw new ErroBancoException("Não foi possível pesquisar o produto. " + ex.getMessage(), ex);
        }
    }

    public List<ProdutoLoja> buscarPorDescricao(long idLoja, String descricao) {
        try (Connection conexao = ConexaoBanco.abrir(configuracao);
                PreparedStatement comando = conexao.prepareStatement(SQL_DESCRICAO)) {
            comando.setLong(1, idLoja);
            comando.setString(2, paraLike(descricao));
            return ler(comando);
        } catch (SQLException ex) {
            throw new ErroBancoException("Não foi possível pesquisar o produto. " + ex.getMessage(), ex);
        }
    }

    private List<ProdutoLoja> ler(PreparedStatement comando) throws SQLException {
        List<ProdutoLoja> produtos = new ArrayList<ProdutoLoja>();
        try (ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                produtos.add(new ProdutoLoja(
                        resultado.getLong("id"),
                        resultado.getString("descricao"),
                        resultado.getString("codigobarras"),
                        resultado.getString("unidade"),
                        resultado.getBigDecimal("preco"),
                        resultado.getBigDecimal("estoque"),
                        resultado.getLong("id_loja")));
            }
        }
        return produtos;
    }

    private String paraLike(String descricao) {
        String texto = descricao == null ? "" : descricao.trim();
        texto = texto.replace("%", "").replace("_", "");
        return "%" + texto + "%";
    }
}
