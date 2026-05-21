package com.crawler.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa um produto que contem multiplos links de lojas para monitoramento de precos.
 */
public class Produto {
    private String nome;
    private List<LinkProduto> links;

    public Produto(String nome) {
        this.nome = nome;
        this.links = new ArrayList<>();
    }

    public Produto(String nome, List<LinkProduto> links) {
        this.nome = nome;
        this.links = links;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<LinkProduto> getLinks() {
        return links;
    }

    public void setLinks(List<LinkProduto> links) {
        this.links = links;
    }

    public void addLink(LinkProduto link) {
        this.links.add(link);
    }

    @Override
    public String toString() {
        return "Produto{" +
                "nome='" + nome + '\'' +
                ", links=" + links +
                '}';
    }
}
