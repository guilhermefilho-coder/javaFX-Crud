package view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import java.io.File;
import java.net.URL;

public class AppView extends Application {
    private FXMLLoader loader;
    private URL url;

    public AppView() {
        this.loader = new FXMLLoader();
        try {
            this.url = new File("view/app.fxml").toURI().toURL();
        } catch (Exception e) {
            System.out.println("Erro na carga do FXML: " + e);
        }
        this.loader.setLocation(this.url);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        Pane pane = loader.<Pane>load();
        Scene scene = new Scene(pane);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Pokédex");
        primaryStage.show();
    }

    @Override
    public void stop() {
        System.exit(0);
    }

    public void run(String[] args) {
        Application.launch(args);
    }
}