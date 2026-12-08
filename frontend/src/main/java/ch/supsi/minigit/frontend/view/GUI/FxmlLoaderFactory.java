package ch.supsi.minigit.frontend.view.GUI;

import ch.supsi.minigit.frontend.model.TranslationsEventHandler;
import javafx.fxml.FXMLLoader;

import java.net.URL;

final class FxmlLoaderFactory {

    private FxmlLoaderFactory() {}

    static FXMLLoader create(URL fxmlUrl, TranslationsEventHandler translationsModel) {
        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        fxmlLoader.setResources(translationsModel.getResourceBundle());
        return fxmlLoader;
    }
}
