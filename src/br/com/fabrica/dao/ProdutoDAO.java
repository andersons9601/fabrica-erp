package br.com.fabrica.dao;

import br.com.fabrica.model.Produto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO implements IGenericDAO<Produto> {

    @Override
    public void salvar(Produto produto) {
        String sql = "INSERT INTO produtos (nome, sku, dimensoes) VALUES (?, ?, ?)";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getSku());
            stmt.setString(3, produto.getDimensoes());

            stmt.executeUpdate();
            System.out.println("✅ Produto salvo com sucesso!");

        } catch (SQLException e) {
            System.out.println("❌ Erro ao salvar produto: " + e.getMessage());
        }
    }

    @Override
    public void atualizar(Produto produto) {
        String sql = "UPDATE produtos SET nome = ?, sku = ?, dimensoes = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getSku());
            stmt.setString(3, produto.getDimensoes());
            stmt.setInt(4, produto.getId());

            stmt.executeUpdate();
            System.out.println("✅ Produto atualizado com sucesso!");

        } catch (SQLException e) {
            System.out.println("❌ Erro ao atualizar produto: " + e.getMessage());
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM produtos WHERE id = ?";

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("✅ Produto excluído com sucesso!");

        } catch (SQLException e) {
            System.out.println("❌ Erro ao excluir produto: " + e.getMessage());
        }
    }

    @Override
    public Produto buscarPorId(int id) {
        String sql = "SELECT * FROM produtos WHERE id = ?";
        Produto produto = null;

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                produto = new Produto();
                produto.setId(rs.getInt("id"));
                produto.setNome(rs.getString("nome"));
                produto.setSku(rs.getString("sku"));
                produto.setDimensoes(rs.getString("dimensoes"));
            }

        } catch (SQLException e) {
            System.out.println("❌ Erro ao buscar produto: " + e.getMessage());
        }
        return produto;
    }

    @Override
    public List<Produto> listarTodos() {
        String sql = "SELECT * FROM produtos";
        List<Produto> produtos = new ArrayList<>();

        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Produto produto = new Produto();
                produto.setId(rs.getInt("id"));
                produto.setNome(rs.getString("nome"));
                produto.setSku(rs.getString("sku"));
                produto.setDimensoes(rs.getString("dimensoes"));
                produtos.add(produto);
            }

        } catch (SQLException e) {
            System.out.println("❌ Erro ao listar produtos: " + e.getMessage());
        }
        return produtos;
    }

    // Verifica se o SKU já existe (usado ao salvar um novo produto)
    public boolean existeSku(String sku) {
        String sql = "SELECT COUNT(*) FROM produtos WHERE sku = ?";
        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sku);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Erro ao verificar SKU: " + e.getMessage());
        }
        return false;
    }

    // Verifica se OUTRO produto já usa esse SKU (usado ao atualizar um produto
    // existente)
    public boolean existeSkuParaOutroProduto(String sku, int id) {
        String sql = "SELECT COUNT(*) FROM produtos WHERE sku = ? AND id <> ?";
        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, sku);
            stmt.setInt(2, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Erro ao verificar SKU para outro produto: " + e.getMessage());
        }
        return false;
    }
}