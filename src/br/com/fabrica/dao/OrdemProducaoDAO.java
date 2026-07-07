package br.com.fabrica.dao;

import br.com.fabrica.model.OrdemProducao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrdemProducaoDAO implements IGenericDAO<OrdemProducao> {

    @Override
    public void salvar(OrdemProducao ordem) {
        String sql = "INSERT INTO ordens_producao (cliente_id, produto_id, quantidade, status, data_entrega) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ordem.getClienteId());
            stmt.setInt(2, ordem.getProdutoId());
            stmt.setInt(3, ordem.getQuantidade());
            stmt.setString(4, ordem.getStatus());
            stmt.setString(5, ordem.getDataEntrega());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("❌ Erro ao salvar Ordem de Produção: " + e.getMessage());
        }
    }

    @Override
    public void atualizar(OrdemProducao ordem) {
        String sql = "UPDATE ordens_producao SET cliente_id = ?, produto_id = ?, quantidade = ?, status = ?, data_entrega = ? WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ordem.getClienteId());
            stmt.setInt(2, ordem.getProdutoId());
            stmt.setInt(3, ordem.getQuantidade());
            stmt.setString(4, ordem.getStatus());
            stmt.setString(5, ordem.getDataEntrega());
            stmt.setInt(6, ordem.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("❌ Erro ao atualizar Ordem: " + e.getMessage());
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM ordens_producao WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("❌ Erro ao excluir Ordem: " + e.getMessage());
        }
    }

    @Override
    public OrdemProducao buscarPorId(int id) { return null; }

    @Override
    public List<OrdemProducao> listarTodos() {
        String sql = "SELECT o.id, o.cliente_id, o.produto_id, o.quantidade, o.status, o.data_entrega, " +
                     "c.razao_social AS nome_cliente, p.nome AS nome_produto " +
                     "FROM ordens_producao o " +
                     "INNER JOIN clientes c ON o.cliente_id = c.id " +
                     "INNER JOIN produtos p ON o.produto_id = p.id";
        
        List<OrdemProducao> lista = new ArrayList<>();
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                OrdemProducao o = new OrdemProducao();
                o.setId(rs.getInt("id"));
                o.setClienteId(rs.getInt("cliente_id"));
                o.setProdutoId(rs.getInt("produto_id"));
                o.setQuantidade(rs.getInt("quantidade"));
                o.setStatus(rs.getString("status"));
                o.setDataEntrega(rs.getString("data_entrega"));
                o.setNomeCliente(rs.getString("nome_cliente"));
                o.setNomeProduto(rs.getString("nome_produto"));
                lista.add(o);
            }
        } catch (SQLException e) {
            System.out.println("❌ Erro ao listar Ordens: " + e.getMessage());
        }
        return lista;
    }
}