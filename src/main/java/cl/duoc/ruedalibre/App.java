package cl.duoc.ruedalibre;

import cl.duoc.ruedalibre.controller.MainController;
import cl.duoc.ruedalibre.dao.BicicletaDAOImpl;
import cl.duoc.ruedalibre.repository.BicicletaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());

        MainController controller = loader.getController();
        controller.inicializar(new BicicletaRepository(new BicicletaDAOImpl()));

        stage.setTitle("Tienda de Bicicletas Ruedalibre");
        stage.setScene(scene);
        stage.show();
    }
}
