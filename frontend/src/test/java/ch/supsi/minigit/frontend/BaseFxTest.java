package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.model.MiniGitModel;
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

        // Se cambiamo nome del singleton MiniGitModel va cambiato anche qua
        Field instanceField = MiniGitModel.class.getDeclaredField("myself");
        instanceField.setAccessible(true);
        instanceField.set(null, null);
    }
}
