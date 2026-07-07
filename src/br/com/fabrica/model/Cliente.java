package br.com.fabrica.model;

public class Cliente {
    private int id;
    private String razaoSocial;
    private String cnpjCpf;
    private String telefone;
    private String endereco;

    public Cliente() {
    }

    public Cliente(String razaoSocial, String cnpjCpf, String telefone, String endereco) {
        this.razaoSocial = razaoSocial;
        this.cnpjCpf = cnpjCpf;
        this.telefone = telefone;
        this.endereco = endereco;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getCnpjCpf() {
        return cnpjCpf;
    }

    public void setCnpjCpf(String cnpjCpf) {
        this.cnpjCpf = cnpjCpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    @Override
    public String toString() {
        return this.getRazaoSocial();
    }
}