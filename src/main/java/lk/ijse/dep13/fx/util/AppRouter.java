package lk.ijse.dep13.fx.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.layout.AnchorPane;

import java.io.IOException;

public class AppRouter {
    public enum Routes {
        MAIN,OPENING_SCENE
    }

    public static AnchorPane getContainer(Routes route) throws IOException {
        AnchorPane container = null;
        if(route == Routes.MAIN){
            container = FXMLLoader.load(AppRouter.class.getResource("/scene/MainScene.fxml"));
        }
        if(route == Routes.OPENING_SCENE){
            container = FXMLLoader.load(AppRouter.class.getResource("/scene/OpeningScene.fxml"));
        }

        return container;
    }
}
