package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.dto.PreferencesDTO;
import ch.supsi.minigit.backend.application.interfaces.PreferencesBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.PreferencesException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PreferencesControllerTest {

    private PreferencesBusinessInterface preferencesModel;

    private TranslationsBusinessInterface translationsModel;

    private PreferencesController controller;

    @BeforeEach
    void setUp() {
        this.preferencesModel = mock(PreferencesBusinessInterface.class);

        this.translationsModel = mock(TranslationsBusinessInterface.class);
        when(this.translationsModel.translate("preferences.saved")).thenReturn("saved");
        when(this.translationsModel.translate("preferences.unchanged")).thenReturn("unchanged");
        when(this.translationsModel.translate(any(PreferencesException.class))).thenReturn("write error");

        this.controller = new PreferencesController(this.preferencesModel, this.translationsModel);
    }

    @Test
    void thePreferencesAndTheSupportedValuesAreOneDto() {
        when(this.preferencesModel.getLanguage()).thenReturn("it-CH");
        when(this.preferencesModel.getPersistence()).thenReturn("database");
        when(this.preferencesModel.getSupportedLanguages()).thenReturn(List.of("en-US", "it-CH"));
        when(this.preferencesModel.getSupportedPersistences()).thenReturn(List.of("database", "filesystem"));

        assertEquals(
                new PreferencesDTO("it-CH", "database", List.of("en-US", "it-CH"), List.of("database", "filesystem")),
                this.controller.getPreferences()
        );
    }

    @Test
    void theFeedbackSaysThatTheSavedPreferencesAreAppliedAfterARestart() {
        when(this.preferencesModel.savePreferences("it-CH", "database")).thenReturn(true);

        assertEquals(info("saved"), this.controller.savePreferences("it-CH", "database"));
    }

    @Test
    void theFeedbackSaysThatThePreferencesHaveNotChanged() {
        when(this.preferencesModel.savePreferences("en-US", "filesystem")).thenReturn(false);

        assertEquals(info("unchanged"), this.controller.savePreferences("en-US", "filesystem"));
    }

    @Test
    void anErrorIsTheFeedbackInsteadOfBeingThrown() {
        when(this.preferencesModel.savePreferences("it-CH", "database"))
                .thenThrow(new PreferencesException("preferences.error.fileWrite", "preferences.properties"));

        assertEquals(error("write error"), this.controller.savePreferences("it-CH", "database"));
    }

    @Test
    void withoutLoadingErrorsTheFeedbackSaysThatThePreferencesWereLoaded() {
        when(this.preferencesModel.getErrorsLoadingPreferences()).thenReturn(List.of());
        when(this.translationsModel.translate("preferences.load.correctly")).thenReturn("loaded");

        assertEquals(info("loaded"), this.controller.getErrorsLoadingPreferences());
    }

    @Test
    void everyLoadingErrorIsTranslatedAndFollowedByThePreferencesInUse() {
        PreferencesException readError = new PreferencesException("preferences.error.fileRead", "preferences.properties");
        PreferencesException writeError = new PreferencesException("preferences.error.fileWrite", "preferences.properties");
        when(this.preferencesModel.getErrorsLoadingPreferences()).thenReturn(List.of(readError, writeError));
        when(this.preferencesModel.getLanguage()).thenReturn("en-US");
        when(this.preferencesModel.getPersistence()).thenReturn("filesystem");
        when(this.translationsModel.translate(readError)).thenReturn("read error");
        when(this.translationsModel.translate(writeError)).thenReturn("write error");
        when(this.translationsModel.translate("preferences.language.en-US")).thenReturn("English");
        when(this.translationsModel.translate("preferences.persistence.filesystem")).thenReturn("File system");
        when(this.translationsModel.translate("preferences.load.inUse", "English", "File system"))
                .thenReturn("in use: English, File system");

        assertEquals(
                new FeedbackDTO(List.of("read error", "write error", "in use: English, File system"), FeedbackType.ERROR),
                this.controller.getErrorsLoadingPreferences()
        );
    }

    private static FeedbackDTO info(String message) {
        return new FeedbackDTO(List.of(message), FeedbackType.INFO);
    }

    private static FeedbackDTO error(String message) {
        return new FeedbackDTO(List.of(message), FeedbackType.ERROR);
    }
}
