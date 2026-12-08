package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.TranslationsDTO;
import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ListResourceBundle;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TranslationsControllerTest {

    // the models are mocked: the translations are a small bundle of the test
    private TranslationsController controller;

    @BeforeEach
    void setUp() {
        TranslationsBusinessInterface translationsModel = mock(TranslationsBusinessInterface.class);
        when(translationsModel.getResourceBundle()).thenReturn(new ListResourceBundle() {
            @Override
            protected Object[][] getContents() {
                return new Object[][]{{"action.quit", "Esci"}, {"file.saved", "File ''{0}'' salvato"}};
            }
        });

        PreferencesBusinessInterface preferencesModel = mock(PreferencesBusinessInterface.class);
        when(preferencesModel.getLanguage()).thenReturn("it-CH");

        this.controller = new TranslationsController(translationsModel, preferencesModel);
    }

    // the ResourceBundle stays in the backend: the frontend gets the language and the texts as they are
    @Test
    void theTranslationsAreTheLanguageAndTheTextsOfTheBundle() {
        assertEquals(
                new TranslationsDTO("it-CH", Map.of("action.quit", "Esci", "file.saved", "File ''{0}'' salvato")),
                this.controller.getTranslations()
        );
    }

    @Test
    void theTextsCannotBeChangedByTheFrontend() {
        Map<String, String> messages = this.controller.getTranslations().messages();

        assertThrows(UnsupportedOperationException.class, () -> messages.put("action.quit", "Quit"));
    }
}
