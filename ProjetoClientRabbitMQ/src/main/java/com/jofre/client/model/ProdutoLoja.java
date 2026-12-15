package com.jofre.client.model;

import java.math.BigDecimal;

public class ProdutoLoja {

    private final long id;
    private final String descricao;
    private final String codigoBarras;
    private final String unidade;
    private final BigDecimal preco;
    private final BigDecimal estoque;
    private final long idLoja;

    public ProdutoLoja(long id, String descricao, String codigoBarras, String unidade, BigDecimal preco,
            BigDecimal estoque, long idLoja) {
        this.id = id;
        this.descricao = descricao;
        this.codigoBarras = codigoBarras;
        this.unidade = unidade;
        this.preco = preco;
        this.estoque = estoque;
        this.idLoja = idLoja;
    }

    public long getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public String getUnidade() {
        return unidade;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public BigDecimal getEstoque() {
        return estoque;
    }

    public long getIdLoja() {
        return idLoja;
    }

    public boolean porQuilo() {
        return unidade != null && "KG".equalsIgnoreCase(unidade.trim());
    }
}
