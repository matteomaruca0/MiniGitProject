package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.BackendDiModule;
import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.GUI.PreferencesViewFxml;
import com.google.inject.Guice;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class PreferencesViewFxmlTest extends BaseFxTest {

    private MiniGitControllerFacadeInterface backend;

    private MiniGitModel model;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;

        // the real backend: the tests that change the preferences stub savePreferences, so that nothing is written
        this.backend = spy(Guice.createInjector(new BackendDiModule()).getInstance(MiniGitControllerFacadeInterface.class));

        MainFx application = this.newApplication(
                binder -> binder.bind(MiniGitControllerFacadeInterface.class).toInstance(this.backend));
        this.model = instance(MiniGitModel.class);
        application.start(stage);
    }

    @AfterEach
    void closeDialog(FxRobot robot) {
        robot.interact(() -> instance(PreferencesViewFxml.class).close());
    }

    private static void openPreferences(FxRobot robot) {
        MenuBar menuBar = robot.lookup("#menuBar").queryAs(MenuBar.class);
        MenuItem preferencesMenuItem = menuBar.getMenus().stream()
                .flatMap(menu -> menu.getItems().stream())
                .filter(item -> "preferencesMenuItem".equals(item.getId()))
                .findFirst()
                .orElseThrow();

        robot.interact(preferencesMenuItem::fire);
    }

    private boolean dialogIsShowing() {
        return instance(PreferencesViewFxml.class).getNode().getScene().getWindow().isShowing();
    }

    private ComboBox<String> comboBox(FxRobot robot, String id) {
        return robot.from(instance(PreferencesViewFxml.class).getNode()).lookup(id).queryComboBox();
    }

    private Button button(FxRobot robot, String id) {
        return robot.from(instance(PreferencesViewFxml.class).getNode()).lookup(id).queryButton();
    }

    private static String feedbackArea(FxRobot robot) {
        return robot.lookup("#userFeedbackBar").queryAs(TextArea.class).getText();
    }

    private static String anotherValue(List<String> values, String currentValue) {
        return values.stream().filter(value -> !value.equals(currentValue)).findFirst().orElseThrow();
    }

    @Test
    void theMenuOpensTheDialogWithTheCurrentPreferences(FxRobot robot) {
        openPreferences(robot);

        ComboBox<String> language = comboBox(robot, "#languageComboBox");
        ComboBox<String> persistence = comboBox(robot, "#persistenceComboBox");

        assertTrue(dialogIsShowing());
        assertEquals(this.model.getSupportedLanguages(), language.getItems());
        assertEquals(this.model.getLanguage(), language.getValue());
        assertEquals(this.model.getSupportedPersistences(), persistence.getItems());
        assertEquals(this.model.getPersistence(), persistence.getValue());
    }

    @Test
    void theValuesAreShownWithTheirTranslatedName(FxRobot robot) {
        openPreferences(robot);

        ComboBox<String> language = comboBox(robot, "#languageComboBox");
        ComboBox<String> persistence = comboBox(robot, "#persistenceComboBox");

        for (String value : language.getItems()) {
            assertEquals(this.model.translate("preferences.language." + value), language.getConverter().toString(value));
        }
        for (String value : persistence.getItems()) {
            assertEquals(this.model.translate("preferences.persistence." + value), persistence.getConverter().toString(value));
        }
    }

    @Test
    void everySupportedValueHasANameInEverySupportedLanguage() {
        for (String language : this.model.getSupportedLanguages()) {
            ResourceBundle translations = new TranslationsPropertiesDataAccess() {}.getTranslations(Locale.forLanguageTag(language));

            for (String value : this.model.getSupportedLanguages()) {
                assertTrue(translations.containsKey("preferences.language." + value), value + " in " + language);
            }
            for (String value : this.model.getSupportedPersistences()) {
                assertTrue(translations.containsKey("preferences.persistence." + value), value + " in " + language);
            }
        }
    }

    @Test
    void cancelClosesTheDialogWithoutSaving(FxRobot robot) {
        openPreferences(robot);
        String feedbackBefore = feedbackArea(robot);

        ComboBox<String> language = comboBox(robot, "#languageComboBox");
        robot.interact(() -> {
            language.setValue(anotherValue(language.getItems(), language.getValue()));
            button(robot, "#cancelButton").fire();
        });

        assertFalse(dialogIsShowing());
        verify(this.backend, never()).savePreferences(anyString(), anyString());
        assertEquals(feedbackBefore, feedbackArea(robot));
    }

    @Test
    void reopeningTheDialogDiscardsTheCancelledChanges(FxRobot robot) {
        openPreferences(robot);
        ComboBox<String> language = comboBox(robot, "#languageComboBox");
        robot.interact(() -> {
            language.setValue(anotherValue(language.getItems(), language.getValue()));
            button(robot, "#cancelButton").fire();
        });

        openPreferences(robot);

        assertTrue(dialogIsShowing());
        assertEquals(this.model.getLanguage(), language.getValue());
    }

    @Test
    void saveSavesThePreferencesAndTheFeedbackAreaSaysTheyAreAppliedAfterARestart(FxRobot robot) {
        openPreferences(robot);

        ComboBox<String> language = comboBox(robot, "#languageComboBox");
        ComboBox<String> persistence = comboBox(robot, "#persistenceComboBox");
        String newLanguage = anotherValue(language.getItems(), language.getValue());
        String newPersistence = anotherValue(persistence.getItems(), persistence.getValue());
        String saved = this.model.translate("preferences.saved");
        doReturn(new FeedbackDTO(List.of(saved), FeedbackType.INFO)).when(this.backend).savePreferences(newLanguage, newPersistence);

        robot.interact(() -> {
            language.setValue(newLanguage);
            persistence.setValue(newPersistence);
            button(robot, "#saveButton").fire();
        });

        assertFalse(dialogIsShowing());
        verify(this.backend).savePreferences(newLanguage, newPersistence);
        assertTrue(feedbackArea(robot).contains(saved));
    }

    @Test
    void savingWithoutChangesSavesNothingAndSaysSoInTheFeedbackArea(FxRobot robot) {
        String language = this.model.getLanguage();
        String persistence = this.model.getPersistence();
        openPreferences(robot);

        // the real backend: the preferences have not changed, so nothing is written
        robot.interact(() -> button(robot, "#saveButton").fire());

        assertFalse(dialogIsShowing());
        verify(this.backend).savePreferences(language, persistence);
        assertEquals(language, this.model.getLanguage());
        assertEquals(persistence, this.model.getPersistence());
        assertTrue(feedbackArea(robot).contains(this.model.translate("preferences.unchanged")));
    }
}
