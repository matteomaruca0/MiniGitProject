package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PreferencesControllerTest {

    // the models are mocked: the preferences file of the user is never touched
    private PreferencesBusinessInterface preferencesModel;

    private PreferencesController controller;

    @BeforeEach
    void setUp() {
        this.preferencesModel = mock(PreferencesBusinessInterface.class);

        TranslationsBusinessInterface translationsModel = mock(TranslationsBusinessInterface.class);
        when(translationsModel.translate("preferences.saved")).thenReturn("saved");
        when(translationsModel.translate("preferences.unchanged")).thenReturn("unchanged");
        when(translationsModel.translate(any(PreferencesException.class))).thenReturn("write error");

        this.controller = new PreferencesController(this.preferencesModel, translationsModel);
    }

    @Test
    void theFeedbackSaysThatTheSavedPreferencesAreAppliedAfterARestart() {
        when(this.preferencesModel.savePreferences("it-CH", "database")).thenReturn(true);

        assertEquals("saved", this.controller.savePreferences("it-CH", "database"));
    }

    @Test
    void theFeedbackSaysThatThePreferencesHaveNotChanged() {
        when(this.preferencesModel.savePreferences("en-US", "filesystem")).thenReturn(false);

        assertEquals("unchanged", this.controller.savePreferences("en-US", "filesystem"));
    }

    @Test
    void anErrorIsTheFeedbackInsteadOfBeingThrown() {
        when(this.preferencesModel.savePreferences("it-CH", "database"))
                .thenThrow(new PreferencesException("preferences.error.fileWrite", "preferences.properties"));

        assertEquals("write error", this.controller.savePreferences("it-CH", "database"));
    }
}
