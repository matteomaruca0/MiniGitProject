package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.controller.ApplicationController;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.PreferencesController;
import ch.supsi.minigit.frontend.controller.QuitController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.GUI.DialogFxView;
import javafx.scene.Scene;
import org.junit.jupiter.api.BeforeEach;
import org.testfx.framework.junit5.ApplicationExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.reflect.Field;

@ExtendWith(ApplicationExtension.class)
public abstract class BaseFxTest {

    protected javafx.stage.Stage primaryStage;

    @BeforeEach
    void resetModel() throws Exception {
        // Porto il singleton MiniGitModel a null per farlo ricreare ad ogni test
        // Anche i controller, perché tengono il MiniGitModel con cui sono stati creati

        // Se cambiamo nome del singleton MiniGitModel va cambiato anche qua
        setSingleton(MiniGitModel.class, null);
        setSingleton(ApplicationController.class, null);
        setSingleton(CommandExecutionController.class, null);
        setSingleton(PreferencesController.class, null);
        setSingleton(QuitController.class, null);
        setSingleton(FileController.class, null);
    }

    // Sostituisce l'istanza di un singleton (campo statico "myself")
    protected static void setSingleton(Class<?> singletonClass, Object instance) throws Exception {
        Field instanceField = singletonClass.getDeclaredField("myself");
        instanceField.setAccessible(true);
        instanceField.set(null, instance);
    }

    // Vero se la finestra del dialog è aperta (il nodo e la scena esistono solo dopo la prima apertura)
    protected static boolean isShowing(DialogFxView dialog) {
        if (dialog.getNode() == null) {
            return false;
        }
        Scene scene = dialog.getNode().getScene();
        return scene != null && scene.getWindow() != null && scene.getWindow().isShowing();
    }
}
