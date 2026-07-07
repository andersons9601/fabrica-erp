package br.com.fabrica.controller;

import br.com.fabrica.dao.BomItemDAO;
import br.com.fabrica.dao.MaterialDAO;
import br.com.fabrica.dao.ProdutoDAO;
import br.com.fabrica.model.BomItem;
import br.com.fabrica.model.Material;
import br.com.fabrica.model.Produto;
import br.com.fabrica.util.AlertaUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

public class BomController {

    @FXML
    private GridPane panelFormulario;
    @FXML
    private ComboBox<Produto> cbProduto;
    @FXML
    private ComboBox<Material> cbMaterial;
    @FXML
    private TextField txtQuantidade;
    @FXML
    private TextField txtPesquisa;

    @FXML
    private TableView<BomItem> tabelaBom;
    @FXML
    private TableColumn<BomItem, String> colProduto;
    @FXML
    private TableColumn<BomItem, String> colMaterial;
    @FXML
    private TableColumn<BomItem, Double> colQuantidade;

    private BomItemDAO bomDao = new BomItemDAO();
    private ProdutoDAO produtoDao = new ProdutoDAO();
    private MaterialDAO materialDao = new MaterialDAO();

    private ObservableList<BomItem> bomObservableList;
    private FilteredList<BomItem> dadosFiltrados;
    private BomItem itemSelecionado;

    @FXML
    public void initialize() {
        colProduto.setCellValueFactory(new PropertyValueFactory<>("nomeProduto"));
        colMaterial.setCellValueFactory(new PropertyValueFactory<>("nomeMaterial"));
        colQuantidade.setCellValueFactory(new PropertyValueFactory<>("quantidade"));

        txtQuantidade.setOnAction(event -> submeterFormularioPorEnter());

        // 🔥 FILTRO: Quantidade aceita apenas números decimais (dígitos, ponto ou
        // vírgula)
        txtQuantidade.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*([\\.,]\\d*)?")) {
                txtQuantidade.setText(newValue.replaceAll("[^\\d.,]", ""));
            }
        });

        // Ouvinte da tabela
        tabelaBom.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                itemSelecionado = newSelection;
                txtQuantidade.setText(String.valueOf(itemSelecionado.getQuantidade()));

                cbProduto.getItems().stream().filter(p -> p.getId() == itemSelecionado.getProdutoId()).findFirst()
                        .ifPresent(cbProduto::setValue);
                cbMaterial.getItems().stream().filter(m -> m.getId() == itemSelecionado.getMaterialId()).findFirst()
                        .ifPresent(cbMaterial::setValue);

                panelFormulario.setVisible(true);
                panelFormulario.setManaged(true);
            }
        });

        // Barra de pesquisa por produto
        txtPesquisa.textProperty().addListener((observable, oldValue, newValue) -> {
            if (dadosFiltrados != null) {
                dadosFiltrados.setPredicate(item -> {
                    if (newValue == null || newValue.trim().isEmpty())
                        return true;
                    String termoBusca = newValue.toLowerCase().trim();
                    return item.getNomeProduto().toLowerCase().contains(termoBusca);
                });
            }
        });

        carregarCombos();
        carregarTabela();
    }

    private void submeterFormularioPorEnter() {
        if (itemSelecionado != null) {
            atualizarBom();
        } else {
            salvarBom();
        }
    }

    @FXML
    public void novoVinculo() {
        limparCampos();
        panelFormulario.setVisible(true);
        panelFormulario.setManaged(true);
    }

    @FXML
    public void salvarBom() {
        try {
            Produto p = cbProduto.getValue();
            Material m = cbMaterial.getValue();
            if (p == null || m == null || txtQuantidade.getText().isEmpty()) {
                AlertaUtil.mostrarErro("Preencha todos os campos antes de salvar.");
                return;
            }
            double qtd = Double.parseDouble(txtQuantidade.getText().replace(",", "."));

            BomItem item = new BomItem(p.getId(), m.getId(), qtd);
            bomDao.salvar(item);
            AlertaUtil.mostrarSucesso("Item adicionado à lista de materiais!");

            limparCampos();
            carregarTabela();
        } catch (Exception e) {
            AlertaUtil.mostrarErro("Erro ao salvar. Verifique a quantidade.");
        }
    }

    @FXML
    public void atualizarBom() {
        if (itemSelecionado != null) {
            try {
                itemSelecionado.setProdutoId(cbProduto.getValue().getId());
                itemSelecionado.setMaterialId(cbMaterial.getValue().getId());
                itemSelecionado.setQuantidade(Double.parseDouble(txtQuantidade.getText().replace(",", ".")));

                bomDao.atualizar(itemSelecionado);
                AlertaUtil.mostrarSucesso("Receita do produto atualizada com sucesso!");

                limparCampos();
                carregarTabela();
            } catch (Exception e) {
                AlertaUtil.mostrarErro("Erro ao atualizar os valores.");
            }
        } else {
            AlertaUtil.mostrarErro("Selecione um item na tabela para editar.");
        }
    }

    @FXML
    public void excluirBom() {
        if (itemSelecionado != null) {
            bomDao.excluir(itemSelecionado.getId());
            AlertaUtil.mostrarSucesso("Item removido da lista de materiais.");
            limparCampos();
            carregarTabela();
        } else {
            AlertaUtil.mostrarErro("Selecione um item para remover.");
        }
    }

    @FXML
    public void limparCampos() {
        itemSelecionado = null;
        cbProduto.setValue(null);
        cbMaterial.setValue(null);
        txtQuantidade.clear();
        tabelaBom.getSelectionModel().clearSelection();

        panelFormulario.setVisible(false);
        panelFormulario.setManaged(false);
    }

    private void carregarTabela() {
        bomObservableList = FXCollections.observableArrayList(bomDao.listarTodos());
        dadosFiltrados = new FilteredList<>(bomObservableList, p -> true);
        SortedList<BomItem> dadosOrdenados = new SortedList<>(dadosFiltrados);
        dadosOrdenados.comparatorProperty().bind(tabelaBom.comparatorProperty());
        tabelaBom.setItems(dadosOrdenados);
    }

    private void carregarCombos() {
        // Aqui é onde o produtoDao DEVE ser usado para preencher a caixinha da tela
        cbProduto.setItems(FXCollections.observableArrayList(produtoDao.listarTodos()));
        cbMaterial.setItems(FXCollections.observableArrayList(materialDao.listarTodos()));
    }
}