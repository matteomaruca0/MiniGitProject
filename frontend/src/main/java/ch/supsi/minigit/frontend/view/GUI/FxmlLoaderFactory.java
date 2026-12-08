package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXMLLoader;

import java.net.URL;

final class FxmlLoaderFactory {

    private FxmlLoaderFactory() {}

    // every FXMLLoader gets the translations of the language in the preferences, so that FXML can use %key texts;
    // the views load their FXML in their constructor, with the translations injected there
    static FXMLLoader create(URL fxmlUrl, TranslationsEventHandler translationsModel) {
        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        fxmlLoader.setResources(translationsModel.getResourceBundle());
        return fxmlLoader;
    }
}
