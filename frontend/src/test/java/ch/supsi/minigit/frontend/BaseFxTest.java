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

    // the injector of the application of the current test
    private Injector injector;

    // a new application for every test, wired as when the GUI starts: new backend, model, controllers and views,
    // with no repository open (Q&A 7). It is called by the @Start methods, which run before any @BeforeEach;
    // the given modules replace some bindings of the application (e.g. a spied backend)
    protected MainFx newApplication(Module... overrides) {
        this.injector = Guice.createInjector(Modules.override(new GuiDiModule()).with(overrides));
        return new MainFx(this.injector);
    }

    // the instance used by the application of the current test (e.g. a view, the model or the backend)
    protected <T> T instance(Class<T> type) {
        return this.injector.getInstance(type);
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
