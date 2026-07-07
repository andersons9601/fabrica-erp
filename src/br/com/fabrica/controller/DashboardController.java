package br.com.fabrica.controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

public class DashboardController {

    @FXML
    private StackPane areaCentral;

    @FXML
    public void abrirClientes() {
        carregarTela("/br/com/fabrica/view/ClienteView.fxml");
    }

    @FXML
    public void abrirProdutos() {
        carregarTela("/br/com/fabrica/view/ProdutoView.fxml");
    }

    @FXML
    public void abrirMateriais() {
        carregarTela("/br/com/fabrica/view/MaterialView.fxml");
    }

    // Método genérico que carrega o FXML solicitado e o coloca no centro da tela
    private void carregarTela(String caminhoFxml) {
        try {
            Parent tela = FXMLLoader.load(getClass().getResource(caminhoFxml));
            areaCentral.getChildren().clear(); // Limpa a tela atual
            areaCentral.getChildren().add(tela); // Adiciona a nova tela
        } catch (IOException e) {
            System.out.println("❌ Erro ao carregar a tela: " + caminhoFxml);
            e.printStackTrace();
        }
    }

    @FXML
    public void abrirEngenharia() {
        carregarTela("/br/com/fabrica/view/BomView.fxml");
    }

    @FXML
    public void abrirOrdens() {
        carregarTela("/br/com/fabrica/view/OrdemView.fxml");
    }
}