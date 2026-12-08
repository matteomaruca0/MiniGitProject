package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.view.GUI.DialogFxView;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.util.Modules;
import javafx.scene.Scene;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;

@ExtendWith(ApplicationExtension.class)
public abstract class BaseFxTest {

    protected javafx.stage.Stage primaryStage;

    private Injector injector;

    protected MainFx newApplication(Module... overrides) {
        this.injector = Guice.createInjector(Modules.override(new GuiDiModule()).with(overrides));
        return new MainFx(this.injector);
    }

    protected <T> T instance(Class<T> type) {
        return this.injector.getInstance(type);
    }

    protected static boolean isShowing(DialogFxView dialog) {
        if (dialog.getNode() == null) {
            return false;
        }
        Scene scene = dialog.getNode().getScene();
        return scene != null && scene.getWindow() != null && scene.getWindow().isShowing();
    }
}
