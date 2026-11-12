package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.backend.application.controller.MiniGitControllerFacade;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.frontend.BaseFxTest;
import ch.supsi.minigit.frontend.MainFx;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.FileController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.Start;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// user stories 10 and 11: "Edit file" makes the text editor editable, "Save file" saves its content into the repository state
class EditFileViewFxmlTest extends BaseFxTest {

    private MiniGitModel model;

    @Start
    void start(Stage stage) throws Exception {
        this.primaryStage = stage;
        // @Start runs before the @BeforeEach of BaseFxTest: the application must get a new model and new controllers,
        // and the repository of the backend, shared by all the tests, must be closed as when the GUI starts (Q&A 7)
        RepositoryModel.getInstance().setCurrentRepository(null);
        setSingleton(MiniGitModel.class, null);
        setSingleton(CommandExecutionController.class, null);
        setSingleton(RepositoryController.class, null);
        setSingleton(FileController.class, null);
        this.model = MiniGitModel.getInstance();
        new MainFx().start(stage);
    }

    @AfterEach
    void closeTheRepository() {
        RepositoryModel.getInstance().setCurrentRepository(null);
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
        assertEquals("", MiniGitControllerFacade.getInstance().readContent("a.txt"));
    }

    @Test
    void saveFileSavesTheContentAndExitsTheEditMode(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("hello"));

        robot.interact(() -> robot.lookup("#saveFileButton").queryButton().fire());

        assertEquals("hello", MiniGitControllerFacade.getInstance().readContent("a.txt"));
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

    // user story 13: the edited file with unsaved edits is marked with an asterisk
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

    // ls -l in the command line marks the edited file with unsaved edits like the file manager
    @Test
    void lsLongShowsTheAsteriskOfTheEditedFileUntilItIsSaved(FxRobot robot) {
        this.newRepositoryWithFiles(robot, "a.txt", "b.txt");
        robot.interact(() -> robot.lookup("#editFileButton").queryButton().fire());
        robot.interact(() -> textEditor(robot).setText("hello"));

        executeCommand(robot, "ls -l");

        String neverCommitted = this.model.translate("file.list.neverCommitted");
        assertEquals(List.of(neverCommitted + "  a.txt", neverCommitted + "  b.txt *"), this.model.getCurrentCommandOutput());
        // the command does not leave the edit mode
        assertEquals(Optional.of("hello"), this.model.getEditedContent());

        robot.interact(() -> robot.lookup("#saveFileButton").queryButton().fire());
        executeCommand(robot, "clear"); //TODO we dont have clear anymore from the backend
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

    // Q&A: reset goes back to the last saved version, not to the last committed one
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
        assertEquals("saved", MiniGitControllerFacade.getInstance().readContent("a.txt"));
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

    // the texts of the cells of the file manager, as the user sees them
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<String> fileManagerTexts(FxRobot robot) {
        return robot.lookup("#fileManagerView .list-cell").queryAllAs(ListCell.class).stream()
                .filter(cell -> !cell.isEmpty())
                .sorted(Comparator.comparingInt(ListCell::getIndex))
                .map(ListCell::getText)
                .toList();
    }

    // a new repository with the given files, the last one selected
    private void newRepositoryWithFiles(FxRobot robot, String... fileNames) {
        robot.interact(() -> robot.lookup("#newButton").queryButton().fire());
        for (String fileName : fileNames) {
            this.model.createFile(fileName);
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
