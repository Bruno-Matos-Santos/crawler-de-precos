package com.crawler.model;

import java.time.LocalDate;

/**
 * Representa um registro historico de preco obtido para um determinado produto.
 */
public class HistoricoPreco {
    private String produto;
    private double preco;
    private String loja;
    private LocalDate data;

    public HistoricoPreco(String produto, double preco, String loja, LocalDate data) {
        this.produto = produto;
        this.preco = preco;
        this.loja = loja;
        this.data = data;
    }

    public String getProduto() {
        return produto;
    }

    public void setProduto(String produto) {
        this.produto = produto;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public String getLoja() {
        return loja;
    }

    public void setLoja(String loja) {
        this.loja = loja;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "HistoricoPreco{" +
                "produto='" + produto + '\'' +
                ", preco=" + preco +
                ", loja='" + loja + '\'' +
                ", data=" + data +
                '}';
    }
}

