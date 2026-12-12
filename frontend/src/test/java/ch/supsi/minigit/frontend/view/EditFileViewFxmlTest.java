package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.interfaces.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EditFileViewFxmlTest extends BaseFxTest {

    private MiniGitModel model;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        MainFx application = this.newApplication();
        this.model = instance(MiniGitModel.class);
        application.start(stage);
    }

    @Test
    void editFileIsEnabledOnlyWhenAFileIsSelected(FxRobot robot) {
        assertTrue(robot.lookup("#editFileButton").queryButton().isDisabled());

        this.newRepositoryWithFiles(robot, "a.txt");

        assertFalse(robot.lookup("#editFileButton").queryButton().isDisabled());
    }

    @Test
    void saveAndResetAreEnabledOnlyInEditMode(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");
        assertTrue(robot.lookup("#saveFileButton").queryButton().isDisabled());
        assertTrue(robot.lookup("#resetButton").queryButton().isDisabled());

        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());

        assertFalse(robot.lookup("#saveFileButton").queryButton().isDisabled());
        assertFalse(robot.lookup("#resetButton").queryButton().isDisabled());
        assertTrue(robot.lookup("#editFileButton").queryButton().isDisabled());
    }

    @Test
    void editFileMakesTheEditorEditable(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");
        assertFalse(textEditor(robot).isEditable());

        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());

        assertTrue(textEditor(robot).isEditable());
        assertEquals(Optional.of("a.txt"), this.model.getEditedFile());
    }

    @Test
    void theTypedContentIsPendingInTheModelUntilSaved(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());

        robot.interact(() -> textEditor(robot).setText("hello"));

        assertEquals(Optional.of("hello"), this.model.getEditedContent());
        assertEquals(Optional.of(""), instance(MiniGitControllerFacadeInterface.class).readContent("a.txt"));
    }

    @Test
    void saveFileSavesTheContentAndExitsTheEditMode(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("hello"));

        robot.interact(() -> robot.lookup("#saveFileButton").queryButton().fire());

        assertEquals(Optional.of("hello"), instance(MiniGitControllerFacadeInterface.class).readContent("a.txt"));
        assertFalse(textEditor(robot).isEditable());
        assertEquals("hello", textEditor(robot).getText());
        assertTrue(robot.lookup("#saveFileButton").queryButton().isDisabled());
    }

    @Test
    void theSavedContentIsShownAfterReselectingTheFile(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt", "b.txt");
        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("hello"));
        robot.interact(() -> robot.lookup("#saveFileButton").queryButton().fire());

        robot.interact(() -> fileManager(robot).getSelectionModel().select("b.txt"));
        assertEquals("", textEditor(robot).getText());

        robot.interact(() -> fileManager(robot).getSelectionModel().select("a.txt"));
        assertEquals("hello", textEditor(robot).getText());
    }

    @Test
    void typingAddsTheAsteriskAndSavingRemovesIt(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt", "b.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());

        robot.interact(() -> textEditor(robot).setText("hello"));

        assertEquals("b.txt *", currentFileName(robot).getText());
        assertEquals(List.of("a.txt", "b.txt *"), fileManagerTexts(robot));

        robot.interact(() -> robot.lookup("#saveFileButton").queryButton().fire());

        assertEquals("b.txt", currentFileName(robot).getText());
        assertEquals(List.of("a.txt", "b.txt"), fileManagerTexts(robot));
    }

    @Test
    void lsLongShowsTheAsteriskOfTheEditedFileUntilItIsSaved(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt", "b.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("hello"));

        executeCommand(robot, "ls -l");

        String neverCommitted = this.model.translate("file.list.neverCommitted");
        assertEquals(List.of(neverCommitted + "  a.txt", neverCommitted + "  b.txt *"), this.model.getCurrentCommandOutput());
        assertEquals(Optional.of("hello"), this.model.getEditedContent());

        robot.interact(() -> robot.lookup("#saveFileButton").queryButton().fire());
        executeCommand(robot, "clear");
        executeCommand(robot, "ls -l b.txt");

        assertEquals(List.of(neverCommitted + "  b.txt"), this.model.getCurrentCommandOutput());
    }

    @Test
    void typingBackTheSavedContentRemovesTheAsterisk(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("hello"));
        assertEquals("a.txt *", currentFileName(robot).getText());

        robot.interact(() -> textEditor(robot).setText(""));

        assertEquals("a.txt", currentFileName(robot).getText());
        assertEquals(List.of("a.txt"), fileManagerTexts(robot));
    }

    @Test
    void resetShowsTheLastSavedVersionAndExitsTheEditMode(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("saved"));
        robot.interact(() -> robot.lookup("#saveFileButton").queryButton().fire());
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("pending"));

        robot.interact(() -> robot.lookup("#resetButton").queryButton().fire());

        assertEquals("saved", textEditor(robot).getText());
        assertEquals(Optional.of("saved"), instance(MiniGitControllerFacadeInterface.class).readContent("a.txt"));
        assertFalse(textEditor(robot).isEditable());
        assertEquals(Optional.empty(), this.model.getEditedFile());
        assertTrue(robot.lookup("#resetButton").queryButton().isDisabled());
    }

    @Test
    void resetRemovesTheAsteriskAndGivesFeedback(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("pending"));
        assertEquals("a.txt *", currentFileName(robot).getText());

        robot.interact(() -> robot.lookup("#resetButton").queryButton().fire());

        assertEquals("a.txt", currentFileName(robot).getText());
        assertEquals(List.of("a.txt"), fileManagerTexts(robot));
        assertEquals(this.model.translate("file.reset", "a.txt"), this.model.getFeedbackMessages().getLast());
    }

    private static Label currentFileName(FxRobot robot) {
        return robot.lookup("#currentFileName").queryAs(Label.class);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<String> fileManagerTexts(FxRobot robot) {
        return robot.lookup("#fileManagerView .list-cell").queryAllAs(ListCell.class).stream()
                .filter(cell -> !cell.isEmpty())
                .sorted(Comparator.comparingInt(ListCell::getIndex))
                .map(ListCell::getText)
                .toList();
    }

    private void newRepositoryWithFiles(FxRobot robot, String... fileNames) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        for (String fileName : fileNames) {
            robot.interact(() -> this.model.createFile(fileName));
        }
        executeCommand(robot, "clear");
    }

    private static TextArea textEditor(FxRobot robot) {
        return robot.lookup("#fileEditor").queryAs(TextArea.class);
    }

    @SuppressWarnings("unchecked")
    private static ListView<String> fileManager(FxRobot robot) {
        return robot.lookup("#fileManagerView").queryAs(ListView.class);
    }

    private static void executeCommand(FxRobot robot, String command) {
        robot.interact(() -> {
            robot.lookup("#commandTextField").queryAs(TextField.class).setText(command);
            robot.lookup("#enterButton").queryButton().fire();
        });
    }
}
