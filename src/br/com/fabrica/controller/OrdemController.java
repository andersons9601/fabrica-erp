package br.com.fabrica.controller;

import br.com.fabrica.dao.ClienteDAO;
import br.com.fabrica.dao.Conexao;
import br.com.fabrica.dao.OrdemProducaoDAO;
import br.com.fabrica.dao.ProdutoDAO;
import br.com.fabrica.model.Cliente;
import br.com.fabrica.model.OrdemProducao;
import br.com.fabrica.model.Produto;
import br.com.fabrica.util.AlertaUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

import java.io.File;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class OrdemController {

    @FXML
    private GridPane panelFormulario;
    @FXML
    private ComboBox<Cliente> cbCliente;
    @FXML
    private ComboBox<Produto> cbProduto;
    @FXML
    private ComboBox<String> cbStatus;
    @FXML
    private TextField txtQuantidade;
    @FXML
    private DatePicker dpData;
    @FXML
    private TextField txtPesquisa;

    @FXML
    private TableView<OrdemProducao> tabelaOrdens;
    @FXML
    private TableColumn<OrdemProducao, Integer> colId;
    @FXML
    private TableColumn<OrdemProducao, String> colCliente;
    @FXML
    private TableColumn<OrdemProducao, String> colProduto;
    @FXML
    private TableColumn<OrdemProducao, Integer> colQtd;
    @FXML
    private TableColumn<OrdemProducao, String> colData;
    @FXML
    private TableColumn<OrdemProducao, String> colStatus;

    private OrdemProducaoDAO ordemDao = new OrdemProducaoDAO();
    private ClienteDAO clienteDao = new ClienteDAO();
    private ProdutoDAO produtoDao = new ProdutoDAO();

    private ObservableList<OrdemProducao> ordensObservableList;
    private FilteredList<OrdemProducao> dadosFiltrados;
    private OrdemProducao ordemSelecionada;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("nomeCliente"));
        colProduto.setCellValueFactory(new PropertyValueFactory<>("nomeProduto"));
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        colData.setCellValueFactory(new PropertyValueFactory<>("dataEntrega"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        cbStatus.setItems(FXCollections.observableArrayList("Confirmado", "Em produção", "Finalizado", "Cancelado"));

        txtQuantidade.setOnAction(event -> submeterFormularioPorEnter());

        // 🔥 FILTRO: Quantidade aceita apenas números inteiros estritos
        txtQuantidade.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtQuantidade.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        // Ouvinte da tabela
        tabelaOrdens.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                ordemSelecionada = newSelection;
                txtQuantidade.setText(String.valueOf(ordemSelecionada.getQuantidade()));
                cbStatus.setValue(ordemSelecionada.getStatus());

                if (ordemSelecionada.getDataEntrega() != null && !ordemSelecionada.getDataEntrega().isEmpty()) {
                    try {
                        dpData.setValue(LocalDate.parse(ordemSelecionada.getDataEntrega()));
                    } catch (Exception e) {
                        dpData.setValue(null);
                    }
                } else {
                    dpData.setValue(null);
                }

                cbCliente.getItems().stream().filter(c -> c.getId() == ordemSelecionada.getClienteId()).findFirst()
                        .ifPresent(cbCliente::setValue);
                cbProduto.getItems().stream().filter(p -> p.getId() == ordemSelecionada.getProdutoId()).findFirst()
                        .ifPresent(cbProduto::setValue);

                panelFormulario.setVisible(true);
                panelFormulario.setManaged(true);
            }
        });

        // Barra de pesquisa dinâmica
        txtPesquisa.textProperty().addListener((observable, oldValue, newValue) -> {
            if (dadosFiltrados != null) {
                dadosFiltrados.setPredicate(ordem -> {
                    if (newValue == null || newValue.trim().isEmpty())
                        return true;
                    String termoBusca = newValue.toLowerCase().trim();
                    if (ordem.getNomeCliente().toLowerCase().contains(termoBusca))
                        return true;
                    if (ordem.getNomeProduto().toLowerCase().contains(termoBusca))
                        return true;
                    return false;
                });
            }
        });

        carregarCombos();
        carregarTabela();
    }

    private void submeterFormularioPorEnter() {
        if (ordemSelecionada != null) {
            atualizarOrdem();
        } else {
            salvarOrdem();
        }
    }

    @FXML
    public void novaOrdem() {
        limparCampos();
        panelFormulario.setVisible(true);
        panelFormulario.setManaged(true);
    }

    private void carregarCombos() {
        cbCliente.setItems(FXCollections.observableArrayList(clienteDao.listarTodos()));
        cbProduto.setItems(FXCollections.observableArrayList(produtoDao.listarTodos()));
    }

    @FXML
    public void salvarOrdem() {
        try {
            Cliente c = cbCliente.getValue();
            Produto p = cbProduto.getValue();
            if (txtQuantidade.getText().trim().isEmpty() || c == null || p == null || dpData.getValue() == null) {
                AlertaUtil.mostrarErro("Todos os campos do formulário são obrigatórios.");
                return;
            }
            int qtd = Integer.parseInt(txtQuantidade.getText().trim());
            String status = cbStatus.getValue() == null ? "Confirmado" : cbStatus.getValue();

            OrdemProducao ordem = new OrdemProducao(c.getId(), p.getId(), qtd, status, dpData.getValue().toString());
            ordemDao.salvar(ordem);
            AlertaUtil.mostrarSucesso("Ordem de Produção lançada com sucesso!");

            limparCampos();
            carregarTabela();
        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro na gravação. Verifique as entradas.");
        }
    }

    @FXML
    public void atualizarOrdem() {
        if (ordemSelecionada != null) {
            try {
                ordemSelecionada.setClienteId(cbCliente.getValue().getId());
                ordemSelecionada.setProdutoId(cbProduto.getValue().getId());
                ordemSelecionada.setQuantidade(Integer.parseInt(txtQuantidade.getText().trim()));
                ordemSelecionada.setStatus(cbStatus.getValue());
                ordemSelecionada.setDataEntrega(dpData.getValue().toString());

                ordemDao.atualizar(ordemSelecionada);
                AlertaUtil.mostrarSucesso("Ordem de Produção atualizada!");

                limparCampos();
                carregarTabela();
            } catch (Exception e) {
                AlertaUtil.mostrarErro("Falha ao atualizar dados.");
            }
        } else {
            AlertaUtil.mostrarErro("Selecione uma ordem na tabela para atualizar.");
        }
    }

    @FXML
    public void excluirOrdem() {
        if (ordemSelecionada != null) {
            ordemDao.excluir(ordemSelecionada.getId());
            AlertaUtil.mostrarSucesso("Ordem de Produção removida.");
            limparCampos();
            carregarTabela();
        } else {
            AlertaUtil.mostrarErro("Selecione uma ordem para remover.");
        }
    }

    @FXML
    public void limparCampos() {
        ordemSelecionada = null;
        txtQuantidade.clear();
        dpData.setValue(null);
        cbCliente.setValue(null);
        cbProduto.setValue(null);
        cbStatus.setValue(null);
        tabelaOrdens.getSelectionModel().clearSelection();

        panelFormulario.setVisible(false);
        panelFormulario.setManaged(false);
    }

    private void carregarTabela() {
        ordensObservableList = FXCollections.observableArrayList(ordemDao.listarTodos());
        dadosFiltrados = new FilteredList<>(ordensObservableList, o -> true);
        SortedList<OrdemProducao> dadosOrdenados = new SortedList<>(dadosFiltrados);
        dadosOrdenados.comparatorProperty().bind(tabelaOrdens.comparatorProperty());
        tabelaOrdens.setItems(dadosOrdenados);
    }

    // 🔥 EMISSÃO DE DOCUMENTOS DE IMPRESSÃO (FICHA DA O.P. SIMPLIFICADA)
    @FXML
    public void imprimirOrdemSelecionada() {
        if (ordemSelecionada == null) {
            AlertaUtil.mostrarErro("Selecione uma Ordem de Produção na tabela para imprimir a ficha técnica.");
            return;
        }
        try {
            File htmlFile = new File("Ficha_OP_" + ordemSelecionada.getId() + ".html");
            try (PrintWriter out = new PrintWriter(htmlFile, "UTF-8")) {
                out.println("<html><head><meta charset='utf-8'><title>Ficha Técnica O.P. #00" + ordemSelecionada.getId() + "</title>");
                out.println("<style>");
                out.println("body{font-family:sans-serif;padding:30px;color:#333;} ");
                out.println(".header{text-align:center;border-bottom:2px solid #2e8b57;padding-bottom:10px;margin-bottom:30px;}");
                out.println("h2, h3{color:#2e8b57;margin:0;}");
                out.println("h3{margin-top:30px;margin-bottom:10px;border-bottom:1px solid #2e8b57;padding-bottom:5px;}");
                out.println(".box{border:1px solid #ddd;padding:20px;background:#f9f9f9;border-radius:5px;line-height:2;}");
                out.println("table{width:100%;border-collapse:collapse;margin-top:10px;}");
                out.println("th,td{border:1px solid #ddd;padding:10px;text-align:left;}");
                out.println("th{background-color:#e8f4ed;color:#333;font-weight:bold;}");
                out.println(".footer{margin-top:50px;text-align:center;font-size:12px;color:#777;border-top:1px dashed #ccc;padding-top:10px;}");
                out.println("</style></head>");
                out.println("<body onload='window.print()'>");
                
                // Cabeçalho do documento
                out.println("<div class='header'><h2>FÁBRICA ERP - ORDEM DE PRODUÇÃO</h2><p>Identificador Único: #00" + ordemSelecionada.getId() + "</p></div>");
                
                // Dados principais com os novos rótulos limpos
                out.println("<div class='box'>");
                out.println("<strong>Cliente:</strong> " + ordemSelecionada.getNomeCliente() + "<br/>");
                out.println("<strong>Produto:</strong> " + ordemSelecionada.getNomeProduto() + "<br/>");
                out.println("<strong>Quantidade:</strong> " + ordemSelecionada.getQuantidade() + "<br/>");
                out.println("<strong>Prazo de entrega:</strong> " + ordemSelecionada.getDataEntrega() + "<br/>");
                out.println("<strong>Status:</strong> <span style='color:#f39c12;font-weight:bold;'>" + ordemSelecionada.getStatus() + "</span><br/>");
                out.println("</div>");

                // Seção de Materiais com a nova estrutura de duas colunas
                out.println("<h3>Materiais</h3>");
                out.println("<table>");
                out.println("<thead><tr><th>matéria prima</th><th>quantidade total</th></tr></thead>");
                out.println("<tbody>");

                // Consulta ao banco buscando os insumos vinculados ao produto
                String sql = "SELECT m.nome, m.unidade_medida, b.quantidade AS qtd_unitaria " +
                             "FROM bom_itens b " +
                             "INNER JOIN materiais m ON b.material_id = m.id " +
                             "WHERE b.produto_id = ? " +
                             "ORDER BY m.nome ASC";
                
                boolean temMateriais = false;
                
                try (Connection conn = Conexao.conectar();
                     PreparedStatement stmt = conn.prepareStatement(sql)) {
                    
                    stmt.setInt(1, ordemSelecionada.getProdutoId());
                    
                    try (ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            temMateriais = true;
                            String nomeMaterial = rs.getString("nome");
                            String unidade = rs.getString("unidade_medida");
                            double qtdUnitaria = rs.getDouble("qtd_unitaria");
                            
                            // Realiza o cálculo da explosão de necessidades para o lote
                            double qtdTotalLote = qtdUnitaria * ordemSelecionada.getQuantidade();

                            out.println("<tr>");
                            out.println("<td>" + nomeMaterial + "</td>");
                            out.println("<td><strong>" + String.format("%.2f", qtdTotalLote) + " " + unidade + "</strong></td>");
                            out.println("</tr>");
                        }
                    }
                } catch (Exception e) {
                    // Ajustado para dar o espaçamento correto em tabelas de 2 colunas
                    out.println("<tr><td colspan='2' style='color:red;'>Erro ao calcular necessidades: " + e.getMessage() + "</td></tr>");
                }

                if (!temMateriais) {
                    out.println("<tr><td colspan='2' style='text-align:center;color:#777;font-style:italic;'>Nenhuma matéria prima associada a este produto.</td></tr>");
                }

                out.println("</tbody></table>");
                
                out.println("<div class='footer'>Documento gerado automaticamente pelo módulo PCP - Fábrica ERP</div>");
                out.println("</body></html>");
            }
            java.awt.Desktop.getDesktop().browse(htmlFile.toURI());
        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao gerar arquivo de impressão: " + e.getMessage());
        }
    }
    // 🔥 EMISSÃO DE DOCUMENTOS DE IMPRESSÃO (LISTA GERAL FILTRADA)
    @FXML
    public void imprimirListaOrdens() {
        try {
            File htmlFile = new File("Relatorio_Pedidos_PCP.html");
            try (PrintWriter out = new PrintWriter(htmlFile, "UTF-8")) {
                out.println("<html><head><meta charset='utf-8'><title>Relatório Geral PCP</title>");
                out.println(
                        "<style>body{font-family:sans-serif;padding:20px;} h2{color:#2e8b57;border-bottom:2px solid #2e8b57;padding-bottom:5px;} table{width:100%;border-collapse:collapse;margin-top:20px;} th,td{border:1px solid #ddd;padding:10px;text-align:left;} th{background-color:#2e8b57;color:white;}</style></head>");
                out.println("<body onload='window.print()'>");
                out.println("<h2>FÁBRICA ERP - RELATÓRIO GLOBAL DE PEDIDOS E PRODUÇÃO</h2>");
                out.println("<p>Lista gerada de acordo com os filtros ativos na tela de monitoramento.</p>");
                out.println(
                        "<table><thead><tr><th>ID</th><th>Cliente</th><th>Produto</th><th>Qtd</th><th>Entrega</th><th>Status</th></tr></thead><tbody>");

                // Varre os itens que estão atualmente visíveis (respeitando a barra de
                // pesquisa!)
                for (OrdemProducao o : dadosFiltrados) {
                    out.println("<tr>");
                    out.println("<td>" + o.getId() + "</td>");
                    out.println("<td>" + o.getNomeCliente() + "</td>");
                    out.println("<td>" + o.getNomeProduto() + "</td>");
                    out.println("<td>" + o.getQuantidade() + "</td>");
                    out.println("<td>" + o.getDataEntrega() + "</td>");
                    out.println("<td>" + o.getStatus() + "</td>");
                    out.println("<tr>");
                }

                out.println("</tbody></table></body></html>");
            }
            java.awt.Desktop.getDesktop().browse(htmlFile.toURI());
        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao emitir relatório completo: " + e.getMessage());
        }
    }
}