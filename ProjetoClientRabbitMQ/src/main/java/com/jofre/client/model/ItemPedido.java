package com.jofre.client.model;

import java.math.BigDecimal;

public class ItemPedido {

    private Long idProduto;
    private String descricao;
    private String codigoBarras;
    private String unidade;
    private BigDecimal quantidade;
    private BigDecimal preco;

    public ItemPedido() {
    }

    public ItemPedido(Long idProduto, String descricao, String codigoBarras, String unidade, BigDecimal quantidade,
            BigDecimal preco) {
        this.idProduto = idProduto;
        this.descricao = descricao;
        this.codigoBarras = codigoBarras;
        this.unidade = unidade;
        this.quantidade = quantidade;
        this.preco = preco;
    }

    public Long getIdProduto() {
        return idProduto;
    }

    public void setIdProduto(Long idProduto) {
        this.idProduto = idProduto;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public String getUnidade() {
        return unidade;
    }

    public void setUnidade(String unidade) {
        this.unidade = unidade;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }
}
