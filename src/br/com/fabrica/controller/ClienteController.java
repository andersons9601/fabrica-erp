package br.com.fabrica.controller;

import br.com.fabrica.dao.ClienteDAO;
import br.com.fabrica.model.Cliente;
import br.com.fabrica.util.AlertaUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;

public class ClienteController {

    @FXML private GridPane panelFormulario; 
    @FXML private TextField txtRazaoSocial;
    @FXML private TextField txtCnpj;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEndereco;
    @FXML private TextField txtPesquisa; // Captura a barra de buscas

    @FXML private TableView<Cliente> tabelaClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colRazao;
    @FXML private TableColumn<Cliente, String> colCnpj;
    @FXML private TableColumn<Cliente, String> colTelefone;
    @FXML private TableColumn<Cliente, String> colEndereco; 

    private ClienteDAO dao = new ClienteDAO();
    private ObservableList<Cliente> clientesObservableList;
    
    // Lista intermediária especial que gerencia filtros visuais
    private FilteredList<Cliente> dadosFiltrados; 
    
    private Cliente clienteSelecionado; 

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRazao.setCellValueFactory(new PropertyValueFactory<>("razaoSocial"));
        colEndereco.setCellValueFactory(new PropertyValueFactory<>("endereco")); 

        // Vincula e autoformata a coluna de CNPJ/CPF
        colCnpj.setCellValueFactory(new PropertyValueFactory<>("cnpjCpf"));
        colCnpj.setCellFactory(column -> new TableCell<Cliente, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatarCnpjCpf(item));
                }
            }
        });

        // Vincula e autoformata a coluna de Telefone
        colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colTelefone.setCellFactory(column -> new TableCell<Cliente, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatarTelefone(item));
                }
            }
        });

        // Restringe a digitação de letras nos campos de input
        txtCnpj.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtCnpj.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        txtTelefone.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtTelefone.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        // Atalhos de submissão rápida com a tecla ENTER
        txtRazaoSocial.setOnAction(event -> submeterFormularioPorEnter());
        txtCnpj.setOnAction(event -> submeterFormularioPorEnter());
        txtTelefone.setOnAction(event -> submeterFormularioPorEnter());
        txtEndereco.setOnAction(event -> submeterFormularioPorEnter());

        // Ouvinte da tabela para abrir e carregar a gaveta ao clicar
        tabelaClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                clienteSelecionado = newSelection;
                txtRazaoSocial.setText(clienteSelecionado.getRazaoSocial());
                txtCnpj.setText(clienteSelecionado.getCnpjCpf());
                txtTelefone.setText(clienteSelecionado.getTelefone());
                txtEndereco.setText(clienteSelecionado.getEndereco());
                
                panelFormulario.setVisible(true);
                panelFormulario.setManaged(true);
            }
        });

        // 🔥 OUVINTE DA BARRA DE PESQUISA: Filtra a tabela a cada letra digitada
        txtPesquisa.textProperty().addListener((observable, oldValue, newValue) -> {
            if (dadosFiltrados != null) {
                dadosFiltrados.setPredicate(cliente -> {
                    // Se a barra de pesquisa estiver vazia, exibe todos os clientes
                    if (newValue == null || newValue.trim().isEmpty()) {
                        return true;
                    }
                    
                    String termoBusca = newValue.toLowerCase().trim();
                    
                    // Condição 1: Verifica se bate com a Razão Social
                    if (cliente.getRazaoSocial().toLowerCase().contains(termoBusca)) {
                        return true;
                    }
                    
                    // Condição 2: Verifica se bate com o CNPJ/CPF (puro ou digitado)
                    if (cliente.getCnpjCpf().contains(termoBusca)) {
                        return true;
                    }
                    
                    return false; // Não encontrou correspondência
                });
            }
        });

        carregarTabela();
    }

    private void submeterFormularioPorEnter() {
        if (clienteSelecionado != null) {
            atualizarCliente();
        } else {
            salvarCliente();
        }
    }

    private String formatarCnpjCpf(String texto) {
        if (texto == null) return "";
        String limpo = texto.replaceAll("[^\\d]", "");
        if (limpo.length() == 11) {
            return limpo.replaceAll("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
        } else if (limpo.length() == 14) {
            return limpo.replaceAll("(\\d{2})(\\d{3})(\\d{3})(\\d{4})(\\d{2})", "$1.$2.$3/$4-$5");
        }
        return limpo;
    }

    private String formatarTelefone(String texto) {
        if (texto == null) return "";
        String limpo = texto.replaceAll("[^\\d]", "");
        if (limpo.length() == 11) {
            return limpo.replaceAll("(\\d{2})(\\d{5})(\\d{4})", "($1) $2-$3");
        } else if (limpo.length() == 10) {
            return limpo.replaceAll("(\\d{2})(\\d{4})(\\d{4})", "($1) $2-$3");
        }
        return limpo;
    }

    @FXML
    public void novoCliente() {
        limparCampos();
        panelFormulario.setVisible(true);
        panelFormulario.setManaged(true);
    }

    @FXML
    public void salvarCliente() {
        if (!panelFormulario.isVisible()) {
            AlertaUtil.mostrarErro("Abra uma ficha ou selecione um registro antes de criar uma cópia.");
            return;
        }
        if (txtRazaoSocial.getText().trim().isEmpty()) {
            AlertaUtil.mostrarErro("A Razão Social é obrigatória.");
            return;
        }

        Cliente novoCliente = new Cliente(
            txtRazaoSocial.getText(),
            txtCnpj.getText(),
            txtTelefone.getText(),
            txtEndereco.getText()
        );
        
        dao.salvar(novoCliente);
        AlertaUtil.mostrarSucesso("Cópia gravada como novo cliente com sucesso!");
        
        limparCampos();
        carregarTabela();
    }

    @FXML
    public void atualizarCliente() {
        if (clienteSelecionado != null) {
            if (txtRazaoSocial.getText().trim().isEmpty()) {
                AlertaUtil.mostrarErro("A Razão Social não pode ficar vazia.");
                return;
            }

            clienteSelecionado.setRazaoSocial(txtRazaoSocial.getText());
            clienteSelecionado.setCnpjCpf(txtCnpj.getText());
            clienteSelecionado.setTelefone(txtTelefone.getText());
            clienteSelecionado.setEndereco(txtEndereco.getText());
            
            dao.atualizar(clienteSelecionado);
            AlertaUtil.mostrarSucesso("Dados do cliente atualizados com sucesso!");
            
            limparCampos();
            carregarTabela();
        } else {
            AlertaUtil.mostrarErro("Selecione um cliente na tabela para poder atualizar.");
        }
    }

    @FXML
    public void excluirCliente() {
        if (clienteSelecionado != null) {
            dao.excluir(clienteSelecionado.getId());
            AlertaUtil.mostrarSucesso("Cliente removido do sistema com sucesso.");
            
            limparCampos();
            carregarTabela();
        } else {
            AlertaUtil.mostrarErro("Selecione um cliente na tabela para poder excluí-lo.");
        }
    }

    @FXML
    public void limparCampos() {
        clienteSelecionado = null;
        txtRazaoSocial.clear();
        txtCnpj.clear();
        txtTelefone.clear();
        txtEndereco.clear();
        txtPesquisa.clear(); // Limpa a barra de buscas ao fechar
        tabelaClientes.getSelectionModel().clearSelection();
        
        panelFormulario.setVisible(false);
        panelFormulario.setManaged(false);
    }

    private void carregarTabela() {
        // Puxa a lista atualizada do SQLite
        clientesObservableList = FXCollections.observableArrayList(dao.listarTodos());
        
        // 1. Envolve os dados dentro da FilteredList (começa exibindo tudo -> p -> true)
        dadosFiltrados = new FilteredList<>(clientesObservableList, p -> true);
        
        // 2. Envolve em uma SortedList para que o usuário ainda consiga ordenar clicando no topo das colunas
        SortedList<Cliente> dadosOrdenados = new SortedList<>(dadosFiltrados);
        dadosOrdenados.comparatorProperty().bind(tabelaClientes.comparatorProperty());
        
        // 3. Joga os dados tratados diretamente na tabela
        tabelaClientes.setItems(dadosOrdenados);
    }
}