package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXMLLoader;

import java.net.URL;

final class FxmlLoaderFactory {

    private FxmlLoaderFactory() {}

    // every FXMLLoader gets the translations of the language in the preferences, so that FXML can use %key texts
    static FXMLLoader create(URL fxmlUrl) {
        // the views load their FXML before getting the model in initialize(): the singleton is used here
        TranslationsEventHandler translationsModel = MiniGitModel.getInstance();

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        fxmlLoader.setResources(translationsModel.getResourceBundle());
        return fxmlLoader;
    }
}
