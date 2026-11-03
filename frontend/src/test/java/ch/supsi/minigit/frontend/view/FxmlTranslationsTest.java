package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;
import ch.supsi.minigit.frontend.BaseFxTest;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.*;

class FxmlTranslationsTest extends BaseFxTest {

    private static final List<String> SUPPORTED_LANGUAGES = List.of("en-US", "it-CH");

    private static final List<String> FXML_FILES = List.of(
            "/aboutview.fxml",
            "/commandlinebar.fxml",
            "/currentbranchview.fxml",
            "/currentfileview.fxml",
            "/filemanagerview.fxml",
            "/helpview.fxml",
            "/menubar.fxml",
            "/newfileview.fxml",
            "/preferencesview.fxml",
            "/texteditorview.fxml",
            "/toolbar.fxml",
            "/userfeedbackbar.fxml"
    );

    private static ResourceBundle translations(String language) {
        return TranslationsPropertiesDataAccess.getInstance().getTranslations(Locale.forLanguageTag(language));
    }

    // loads the FXML without its view, returning the elements by fx:id
    private static Map<String, Object> load(String fxml, ResourceBundle translations) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(FxmlTranslationsTest.class.getResource(fxml), translations);
        fxmlLoader.load();
        return fxmlLoader.getNamespace();
    }

    @Test
    void everyFxmlKeyHasATranslationInEverySupportedLanguage() {
        // FXMLLoader fails if a %key is missing from the bundle
        for (String language : SUPPORTED_LANGUAGES) {
            ResourceBundle translations = translations(language);
            for (String fxml : FXML_FILES) {
                assertDoesNotThrow(() -> load(fxml, translations), fxml + " in " + language);
            }
        }
    }

    @Test
    void switchingLanguageSwitchesTheFxmlTexts() throws IOException {
        Map<String, Object> english = load("/commandlinebar.fxml", translations("en-US"));
        Map<String, Object> italian = load("/commandlinebar.fxml", translations("it-CH"));

        assertEquals("Command", ((Label) english.get("commandLabel")).getText());
        assertEquals("Comando", ((Label) italian.get("commandLabel")).getText());
        assertEquals("Enter", ((Button) english.get("enterButton")).getText());
        assertEquals("Invio", ((Button) italian.get("enterButton")).getText());
    }

    @Test
    void menuTextsAreTranslated() throws IOException {
        Map<String, Object> italian = load("/menubar.fxml", translations("it-CH"));

        assertEquals("Modifica", ((Menu) italian.get("editMenu")).getText());
        assertEquals("Nuovo repository...", ((MenuItem) italian.get("newMenuItem")).getText());
    }
}
