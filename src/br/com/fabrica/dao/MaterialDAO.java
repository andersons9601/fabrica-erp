package br.com.fabrica.dao;

import br.com.fabrica.model.Material;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MaterialDAO implements IGenericDAO<Material> {

    @Override
    public void salvar(Material material) {
        String sql = "INSERT INTO materiais (nome, unidade_medida, custo_unitario) VALUES (?, ?, ?)";
        
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, material.getNome());
            stmt.setString(2, material.getUnidadeMedida());
            stmt.setDouble(3, material.getCustoUnitario());
            
            stmt.executeUpdate();
            System.out.println("✅ Material salvo com sucesso!");
            
        } catch (SQLException e) {
            System.out.println("❌ Erro ao salvar material: " + e.getMessage());
        }
    }

    @Override
    public void atualizar(Material material) {
        String sql = "UPDATE materiais SET nome = ?, unidade_medida = ?, custo_unitario = ? WHERE id = ?";
        
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, material.getNome());
            stmt.setString(2, material.getUnidadeMedida());
            stmt.setDouble(3, material.getCustoUnitario());
            stmt.setInt(4, material.getId());
            
            stmt.executeUpdate();
            System.out.println("✅ Material atualizado com sucesso!");
            
        } catch (SQLException e) {
            System.out.println("❌ Erro ao atualizar material: " + e.getMessage());
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM materiais WHERE id = ?";
        
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("✅ Material excluído com sucesso!");
            
        } catch (SQLException e) {
            System.out.println("❌ Erro ao excluir material: " + e.getMessage());
        }
    }

    @Override
    public Material buscarPorId(int id) {
        String sql = "SELECT * FROM materiais WHERE id = ?";
        Material material = null;
        
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                material = new Material();
                material.setId(rs.getInt("id"));
                material.setNome(rs.getString("nome"));
                material.setUnidadeMedida(rs.getString("unidade_medida"));
                material.setCustoUnitario(rs.getDouble("custo_unitario"));
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erro ao buscar material: " + e.getMessage());
        }
        return material;
    }

    @Override
    public List<Material> listarTodos() {
        String sql = "SELECT * FROM materiais";
        List<Material> materiais = new ArrayList<>();
        
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Material material = new Material();
                material.setId(rs.getInt("id"));
                material.setNome(rs.getString("nome"));
                material.setUnidadeMedida(rs.getString("unidade_medida"));
                material.setCustoUnitario(rs.getDouble("custo_unitario"));
                materiais.add(material);
            }
            
        } catch (SQLException e) {
            System.out.println("❌ Erro ao listar materiais: " + e.getMessage());
        }
        return materiais;
    }
}