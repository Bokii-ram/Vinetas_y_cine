package cl.duoc.vinetacine.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/cl/duoc/vinetacine/fxml/principal-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Viñeta & Cine - Gestión de Artículos");
        stage.setScene(scene);
        stage.show();
    }
}
