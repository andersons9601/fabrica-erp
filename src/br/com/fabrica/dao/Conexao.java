package br.com.fabrica.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexao {
    
    // Nome do arquivo do banco de dados que será gerado na raiz do projeto
    private static final String URL = "jdbc:sqlite:banco_fabrica.db";

    public static Connection conectar() {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            System.out.println("❌ Erro de conexão com o banco: " + e.getMessage());
            return null;
        }
    }

    public static void criarTabelas() {
        // Os scripts SQL da nossa modelagem baseada no Odoo
        String sqlClientes = "CREATE TABLE IF NOT EXISTS clientes (id INTEGER PRIMARY KEY AUTOINCREMENT, razao_social VARCHAR(150) NOT NULL, cnpj_cpf VARCHAR(20), telefone VARCHAR(20), endereco TEXT);";
        String sqlProdutos = "CREATE TABLE IF NOT EXISTS produtos (id INTEGER PRIMARY KEY AUTOINCREMENT, nome VARCHAR(100) NOT NULL, sku VARCHAR(30) UNIQUE, dimensoes VARCHAR(50));";
        String sqlMateriais = "CREATE TABLE IF NOT EXISTS materiais (id INTEGER PRIMARY KEY AUTOINCREMENT, nome VARCHAR(100) NOT NULL, unidade_medida VARCHAR(10) NOT NULL, custo_unitario REAL);";
        String sqlBom = "CREATE TABLE IF NOT EXISTS bom_itens (id INTEGER PRIMARY KEY AUTOINCREMENT, produto_id INTEGER, material_id INTEGER, quantidade REAL NOT NULL, FOREIGN KEY(produto_id) REFERENCES produtos(id), FOREIGN KEY(material_id) REFERENCES materiais(id));";
        String sqlOrdens = "CREATE TABLE IF NOT EXISTS ordens_producao (id INTEGER PRIMARY KEY AUTOINCREMENT, cliente_id INTEGER, produto_id INTEGER, quantidade INTEGER NOT NULL, status VARCHAR(50) DEFAULT 'Aguardando Insumos', data_entrega DATE, FOREIGN KEY(cliente_id) REFERENCES clientes(id), FOREIGN KEY(produto_id) REFERENCES produtos(id));";

        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            // Executa a criação de todas as tabelas
            stmt.execute(sqlClientes);
            stmt.execute(sqlProdutos);
            stmt.execute(sqlMateriais);
            stmt.execute(sqlBom);
            stmt.execute(sqlOrdens);
            System.out.println("✅ Sucesso: Todas as tabelas do ERP foram verificadas/criadas no SQLite!");
        } catch (SQLException e) {
            System.out.println("❌ Erro ao criar tabelas: " + e.getMessage());
        }
    }
}