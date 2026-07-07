package br.com.fabrica.model;

public class BomItem {
    private int id;
    private int produtoId;
    private int materialId;
    private double quantidade;
    
    // Nomes para exibição na Tabela (vindos do JOIN no SQL)
    private String nomeProduto;
    private String nomeMaterial;

    public BomItem() {}

    public BomItem(int produtoId, int materialId, double quantidade) {
        this.produtoId = produtoId;
        this.materialId = materialId;
        this.quantidade = quantidade;
    }

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getProdutoId() { return produtoId; }
    public void setProdutoId(int produtoId) { this.produtoId = produtoId; }

    public int getMaterialId() { return materialId; }
    public void setMaterialId(int materialId) { this.materialId = materialId; }

    public double getQuantidade() { return quantidade; }
    public void setQuantidade(double quantidade) { this.quantidade = quantidade; }

    public String getNomeProduto() { return nomeProduto; }
    public void setNomeProduto(String nomeProduto) { this.nomeProduto = nomeProduto; }

    public String getNomeMaterial() { return nomeMaterial; }
    public void setNomeMaterial(String nomeMaterial) { this.nomeMaterial = nomeMaterial; }
}