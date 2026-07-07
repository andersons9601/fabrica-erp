package br.com.fabrica.model;

public class Produto {
    private int id;
    private String nome;
    private String sku;
    private String dimensoes;

    public Produto() {
    }

    public Produto(String nome, String sku, String dimensoes) {
        this.nome = nome;
        this.sku = sku;
        this.dimensoes = dimensoes;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getDimensoes() {
        return dimensoes;
    }

    public void setDimensoes(String dimensoes) {
        this.dimensoes = dimensoes;
    }

    @Override
    public String toString() {
        return this.getNome();
    }
}