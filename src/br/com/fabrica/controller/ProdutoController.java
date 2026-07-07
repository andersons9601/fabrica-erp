package br.com.fabrica.controller;

import br.com.fabrica.dao.ProdutoDAO;
import br.com.fabrica.model.Produto;
import br.com.fabrica.util.AlertaUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

public class ProdutoController {

    @FXML private GridPane panelFormulario; 
    @FXML private TextField txtNome;  
    @FXML private TextField txtSku;   
    @FXML private TextField txtDimensoes;
    @FXML private TextField txtPesquisa; // Barra de pesquisa

    @FXML private TableView<Produto> tabelaProdutos;
    @FXML private TableColumn<Produto, Integer> colId;
    @FXML private TableColumn<Produto, String> colNome;
    @FXML private TableColumn<Produto, String> colSku;
    @FXML private TableColumn<Produto, String> colDimensoes;

    private ProdutoDAO dao = new ProdutoDAO();
    private ObservableList<Produto> produtosObservableList;
    private FilteredList<Produto> dadosFiltrados;
    private Produto produtoSelecionado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colSku.setCellValueFactory(new PropertyValueFactory<>("sku"));
        colDimensoes.setCellValueFactory(new PropertyValueFactory<>("dimensoes"));

        // 🔥 ATALHO DO ENTER: Gravação ou atualização ao pressionar Enter nos inputs
        txtNome.setOnAction(event -> submeterFormularioPorEnter());
        txtSku.setOnAction(event -> submeterFormularioPorEnter());
        txtDimensoes.setOnAction(event -> submeterFormularioPorEnter());

        // Ouvinte da tabela
        tabelaProdutos.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                produtoSelecionado = newSelection;
                txtNome.setText(produtoSelecionado.getNome());
                txtSku.setText(produtoSelecionado.getSku());
                txtDimensoes.setText(produtoSelecionado.getDimensoes());
                
                panelFormulario.setVisible(true);
                panelFormulario.setManaged(true);
            }
        });

        // 🔥 FILTRO DINÂMICO: Pesquisa em tempo real por Referência ou Descrição
        txtPesquisa.textProperty().addListener((observable, oldValue, newValue) -> {
            if (dadosFiltrados != null) {
                dadosFiltrados.setPredicate(produto -> {
                    if (newValue == null || newValue.trim().isEmpty()) {
                        return true;
                    }
                    String termoBusca = newValue.toLowerCase().trim();
                    
                    if (produto.getNome().toLowerCase().contains(termoBusca)) return true;
                    if (produto.getSku().toLowerCase().contains(termoBusca)) return true;
                    
                    return false;
                });
            }
        });

        carregarTabela();
    }

    private void submeterFormularioPorEnter() {
        if (produtoSelecionado != null) {
            atualizarProduto();
        } else {
            salvarProduto();
        }
    }

    @FXML
    public void novoProduto() {
        limparCampos();
        panelFormulario.setVisible(true);
        panelFormulario.setManaged(true);
    }

    @FXML
    public void salvarProduto() {
        if (!panelFormulario.isVisible()) {
            AlertaUtil.mostrarErro("Abra a ficha de um produto ou clique em Novo antes de gerar uma cópia.");
            return;
        }

        String refInformada = txtNome.getText().trim();
        String descInformada = txtSku.getText().trim();

        if (refInformada.isEmpty() || descInformada.isEmpty()) {
            AlertaUtil.mostrarErro("Código de Referência e Descrição são obrigatórios.");
            return;
        }

        if (dao.existeSku(descInformada)) {
            AlertaUtil.mostrarErro("Não foi possível salvar.\nA descrição '" + descInformada + "' já está cadastrada!");
            return;
        }

        Produto novoProduto = new Produto(refInformada, descInformada, txtDimensoes.getText());
        dao.salvar(novoProduto);
        AlertaUtil.mostrarSucesso("Cópia gerada e salva como um novo produto!");
        
        limparCampos();
        carregarTabela();
    }

    @FXML
    public void atualizarProduto() {
        if (produtoSelecionado != null) {
            String refInformada = txtNome.getText().trim();
            String descInformada = txtSku.getText().trim();

            if (refInformada.isEmpty() || descInformada.isEmpty()) {
                AlertaUtil.mostrarErro("Campos obrigatórios vazios.");
                return;
            }

            if (dao.existeSkuParaOutroProduto(descInformada, produtoSelecionado.getId())) {
                AlertaUtil.mostrarErro("Essa Descrição já pertence a outro produto!");
                return;
            }

            produtoSelecionado.setNome(refInformada);
            produtoSelecionado.setSku(descInformada);
            produtoSelecionado.setDimensoes(txtDimensoes.getText());
            
            dao.atualizar(produtoSelecionado);
            AlertaUtil.mostrarSucesso("Produto atualizado com sucesso!");
            
            limparCampos();
            carregarTabela();
        } else {
            AlertaUtil.mostrarErro("Selecione um produto na tabela para atualizar.");
        }
    }

    @FXML
    public void excluirProduto() {
        if (produtoSelecionado != null) {
            dao.excluir(produtoSelecionado.getId());
            AlertaUtil.mostrarSucesso("Produto removido do catálogo.");
            limparCampos();
            carregarTabela();
        } else {
            AlertaUtil.mostrarErro("Selecione um produto na tabela para excluir.");
        }
    }

    @FXML
    public void limparCampos() {
        produtoSelecionado = null;
        txtNome.clear();
        txtSku.clear();
        txtDimensoes.clear();
        txtPesquisa.clear();
        tabelaProdutos.getSelectionModel().clearSelection();
        
        panelFormulario.setVisible(false);
        panelFormulario.setManaged(false);
    }

    private void carregarTabela() {
        produtosObservableList = FXCollections.observableArrayList(dao.listarTodos());
        dadosFiltrados = new FilteredList<>(produtosObservableList, p -> true);
        SortedList<Produto> dadosOrdenados = new SortedList<>(dadosFiltrados);
        dadosOrdenados.comparatorProperty().bind(tabelaProdutos.comparatorProperty());
        tabelaProdutos.setItems(dadosOrdenados);
    }
}