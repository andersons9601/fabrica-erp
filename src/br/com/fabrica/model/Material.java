package br.com.fabrica.model;

public class Material {
    private int id;
    private String nome;
    private String unidadeMedida;
    private double custoUnitario;

    public Material() {
    }

    public Material(String nome, String unidadeMedida, double custoUnitario) {
        this.nome = nome;
        this.unidadeMedida = unidadeMedida;
        this.custoUnitario = custoUnitario;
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

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public void setUnidadeMedida(String unidadeMedida) {
        this.unidadeMedida = unidadeMedida;
    }

    public double getCustoUnitario() {
        return custoUnitario;
    }

    public void setCustoUnitario(double custoUnitario) {
        this.custoUnitario = custoUnitario;
    }

    @Override
    public String toString() {
        return this.getNome();
    }
}