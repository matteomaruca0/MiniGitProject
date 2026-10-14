package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.MiniGitControllerFacade;
import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.backend.dataaccess.properties.TranslationsPropertiesDataAccess;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.model.MiniGitModel;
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

        // the real backend, but the preferences are not written to the preferences file of the user
        this.backend = spy(MiniGitControllerFacade.getInstance());
        doNothing().when(this.backend).setLanguage(anyString());
        doNothing().when(this.backend).setPersistence(anyString());

        this.model = new MiniGitModel(this.backend) {};
        setSingleton(MiniGitModel.class, this.model);

        new MainFx().start(stage);
    }

    @AfterEach
    void closeDialog(FxRobot robot) {
        robot.interact(() -> PreferencesViewFxml.getInstance().close());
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

    private static boolean dialogIsShowing() {
        return PreferencesViewFxml.getInstance().getNode().getScene().getWindow().isShowing();
    }

    private static ComboBox<String> comboBox(FxRobot robot, String id) {
        return robot.from(PreferencesViewFxml.getInstance().getNode()).lookup(id).queryComboBox();
    }

    private static Button button(FxRobot robot, String id) {
        return robot.from(PreferencesViewFxml.getInstance().getNode()).lookup(id).queryButton();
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
            ResourceBundle translations = TranslationsPropertiesDataAccess.getInstance().getTranslations(Locale.forLanguageTag(language));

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
        verify(this.backend, never()).setLanguage(anyString());
        verify(this.backend, never()).setPersistence(anyString());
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

        robot.interact(() -> {
            language.setValue(newLanguage);
            persistence.setValue(newPersistence);
            button(robot, "#saveButton").fire();
        });

        assertFalse(dialogIsShowing());
        verify(this.backend).setLanguage(newLanguage);
        verify(this.backend).setPersistence(newPersistence);
        assertTrue(feedbackArea(robot).contains(this.model.translate("preferences.saved")));
    }

    @Test
    void savingWithoutChangesSavesNothingAndSaysSoInTheFeedbackArea(FxRobot robot) {
        openPreferences(robot);

        robot.interact(() -> button(robot, "#saveButton").fire());

        assertFalse(dialogIsShowing());
        verify(this.backend, never()).setLanguage(anyString());
        verify(this.backend, never()).setPersistence(anyString());
        assertTrue(feedbackArea(robot).contains(this.model.translate("preferences.unchanged")));
    }
}
