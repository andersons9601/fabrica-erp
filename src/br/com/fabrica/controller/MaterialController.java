package br.com.fabrica.controller;

import br.com.fabrica.dao.MaterialDAO;
import br.com.fabrica.model.Material;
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

public class MaterialController {

    @FXML private GridPane panelFormulario; 
    @FXML private TextField txtNome;
    @FXML private TextField txtUnidade;
    @FXML private TextField txtCusto;
    @FXML private TextField txtPesquisa; // Barra de pesquisa

    @FXML private TableView<Material> tabelaMateriais;
    @FXML private TableColumn<Material, Integer> colId;
    @FXML private TableColumn<Material, String> colNome;
    @FXML private TableColumn<Material, String> colUnidade;
    @FXML private TableColumn<Material, Double> colCusto;

    private MaterialDAO dao = new MaterialDAO();
    private ObservableList<Material> materiaisObservableList;
    private FilteredList<Material> dadosFiltrados;
    private Material materialSelecionado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colUnidade.setCellValueFactory(new PropertyValueFactory<>("unidadeMedida"));
        colCusto.setCellValueFactory(new PropertyValueFactory<>("custoUnitario"));

        // 🔥 ATALHO DO ENTER: Confirmação rápida de envio de dados
        txtNome.setOnAction(event -> submeterFormularioPorEnter());
        txtUnidade.setOnAction(event -> submeterFormularioPorEnter());
        txtCusto.setOnAction(event -> submeterFormularioPorEnter());

        // Ouvinte da tabela
        tabelaMateriais.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                materialSelecionado = newSelection;
                txtNome.setText(materialSelecionado.getNome());
                txtUnidade.setText(materialSelecionado.getUnidadeMedida());
                txtCusto.setText(String.valueOf(materialSelecionado.getCustoUnitario()));
                
                panelFormulario.setVisible(true);
                panelFormulario.setManaged(true);
            }
        });

        // 🔥 FILTRO DINÂMICO: Pesquisa por nome de insumos/materiais
        txtPesquisa.textProperty().addListener((observable, oldValue, newValue) -> {
            if (dadosFiltrados != null) {
                dadosFiltrados.setPredicate(material -> {
                    if (newValue == null || newValue.trim().isEmpty()) {
                        return true;
                    }
                    String termoBusca = newValue.toLowerCase().trim();
                    return material.getNome().toLowerCase().contains(termoBusca);
                });
            }
        });

        carregarTabela();
    }

    private void submeterFormularioPorEnter() {
        if (materialSelecionado != null) {
            atualizarMaterial();
        } else {
            salvarMaterial();
        }
    }

    @FXML
    public void novoMaterial() {
        limparCampos();
        panelFormulario.setVisible(true);
        panelFormulario.setManaged(true);
    }

    @FXML
    public void salvarMaterial() {
        if (!panelFormulario.isVisible()) {
            AlertaUtil.mostrarErro("Abra a ficha de um material ou clique em Novo antes de gerar uma cópia.");
            return;
        }
        if (txtNome.getText().trim().isEmpty()) {
            AlertaUtil.mostrarErro("O Nome do Material é obrigatório.");
            return;
        }

        try {
            double custo = Double.parseDouble(txtCusto.getText().replace(",", "."));
            Material novoMaterial = new Material(txtNome.getText(), txtUnidade.getText(), custo);
            
            dao.salvar(novoMaterial);
            AlertaUtil.mostrarSucesso("Cópia gravada como novo material no estoque!");
            
            limparCampos();
            carregarTabela();
        } catch (NumberFormatException e) {
            AlertaUtil.mostrarErro("Valor inválido no campo Custo. Digite apenas números.");
        }
    }

    @FXML
    public void atualizarMaterial() {
        if (materialSelecionado != null) {
            if (txtNome.getText().trim().isEmpty()) {
                AlertaUtil.mostrarErro("O Nome do Material não pode ficar vazio.");
                return;
            }

            try {
                double custo = Double.parseDouble(txtCusto.getText().replace(",", "."));
                
                materialSelecionado.setNome(txtNome.getText());
                materialSelecionado.setUnidadeMedida(txtUnidade.getText());
                materialSelecionado.setCustoUnitario(custo);
                
                dao.atualizar(materialSelecionado);
                AlertaUtil.mostrarSucesso("Material atualizado com sucesso!");
                
                limparCampos();
                carregarTabela();
            } catch (NumberFormatException e) {
                AlertaUtil.mostrarErro("Valor numérico inválido para o Custo.");
            }
        } else {
            AlertaUtil.mostrarErro("Selecione um material na tabela para atualizar.");
        }
    }

    @FXML
    public void excluirMaterial() {
        if (materialSelecionado != null) {
            dao.excluir(materialSelecionado.getId());
            AlertaUtil.mostrarSucesso("Material excluído do estoque.");
            limparCampos();
            carregarTabela();
        } else {
            AlertaUtil.mostrarErro("Selecione um material na tabela para excluir.");
        }
    }

    @FXML
    public void limparCampos() {
        materialSelecionado = null;
        txtNome.clear();
        txtUnidade.clear();
        txtCusto.clear();
        txtPesquisa.clear();
        tabelaMateriais.getSelectionModel().clearSelection();
        
        panelFormulario.setVisible(false);
        panelFormulario.setManaged(false);
    }

    private void carregarTabela() {
        materiaisObservableList = FXCollections.observableArrayList(dao.listarTodos());
        dadosFiltrados = new FilteredList<>(materiaisObservableList, m -> true);
        SortedList<Material> dadosOrdenados = new SortedList<>(dadosFiltrados);
        dadosOrdenados.comparatorProperty().bind(tabelaMateriais.comparatorProperty());
        tabelaMateriais.setItems(dadosOrdenados);
    }
}