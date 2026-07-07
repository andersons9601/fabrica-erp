package br.com.fabrica.app;

import br.com.fabrica.dao.Conexao;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApplication extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Conexao.criarTabelas();

        // Carrega o arquivo visual FXML
       Parent root = FXMLLoader.load(getClass().getResource("/br/com/fabrica/view/DashboardView.fxml"));

        Scene scene = new Scene(root, 800, 600);

        primaryStage.setTitle("ERP Fábrica - Cadastro de Clientes");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}