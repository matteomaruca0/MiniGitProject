package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.fxml.FXMLLoader;

import java.net.URL;

final class FxmlLoaderFactory {

    private FxmlLoaderFactory() {}

    // every FXMLLoader gets the translations of the language in the preferences, so that FXML can use %key texts
    static FXMLLoader create(URL fxmlUrl) {
        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        fxmlLoader.setResources(MiniGitModel.getInstance().getResourceBundle());
        return fxmlLoader;
    }
}
