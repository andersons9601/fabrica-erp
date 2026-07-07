package br.com.fabrica.dao;

import br.com.fabrica.model.BomItem;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BomItemDAO implements IGenericDAO<BomItem> {

    @Override
    public void salvar(BomItem item) {
        String sql = "INSERT INTO bom_itens (produto_id, material_id, quantidade) VALUES (?, ?, ?)";
        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, item.getProdutoId());
            stmt.setInt(2, item.getMaterialId());
            stmt.setDouble(3, item.getQuantidade());
            stmt.executeUpdate();
            System.out.println("✅ Item da receita salvo com sucesso!");
        } catch (SQLException e) {
            System.out.println("❌ Erro ao salvar receita: " + e.getMessage());
        }
    }

    @Override
    public void atualizar(BomItem item) {
        String sql = "UPDATE bom_itens SET produto_id = ?, material_id = ?, quantidade = ? WHERE id = ?";
        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, item.getProdutoId());
            stmt.setInt(2, item.getMaterialId());
            stmt.setDouble(3, item.getQuantidade());
            stmt.setInt(4, item.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("❌ Erro ao atualizar item da lista: " + e.getMessage());
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM bom_itens WHERE id = ?";
        try (Connection conn = Conexao.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
        }
    }

    @Override
    public BomItem buscarPorId(int id) {
        return null;
    }

    @Override
    public List<BomItem> listarTodos() {
        // O ORDER BY p.nome garante que os materiais fiquem agrupados na "pasta" do produto
        String sql = "SELECT b.id, b.produto_id, b.material_id, b.quantidade, " +
                     "p.nome AS nome_produto, m.nome AS nome_material " +
                     "FROM bom_itens b " +
                     "INNER JOIN produtos p ON b.produto_id = p.id " +
                     "INNER JOIN materiais m ON b.material_id = m.id " +
                     "ORDER BY p.nome ASC, m.nome ASC";
                     
        List<BomItem> itens = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                BomItem item = new BomItem();
                item.setId(rs.getInt("id"));
                item.setProdutoId(rs.getInt("produto_id"));
                item.setMaterialId(rs.getInt("material_id"));
                item.setQuantidade(rs.getDouble("quantidade"));
                item.setNomeProduto(rs.getString("nome_produto"));
                item.setNomeMaterial(rs.getString("nome_material"));
                itens.add(item);
            }
        } catch (SQLException e) {
            System.out.println("❌ Erro ao listar receitas: " + e.getMessage());
        }
        return itens;
    }
}