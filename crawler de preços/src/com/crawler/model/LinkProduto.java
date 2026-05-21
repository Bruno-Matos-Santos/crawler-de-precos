package com.crawler.model;

/**
 * Representa um link de um produto em uma determinada loja.
 */
public class LinkProduto {
    private String loja;
    private String url;

    public LinkProduto(String loja, String url) {
        this.loja = loja;
        this.url = url;
    }

    public String getLoja() {
        return loja;
    }

    public void setLoja(String loja) {
        this.loja = loja;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    @Override
    public String toString() {
        return "LinkProduto{" +
                "loja='" + loja + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
