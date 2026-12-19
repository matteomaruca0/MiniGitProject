package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.command.*;
import ch.supsi.minigit.frontend.controller.*;
import ch.supsi.minigit.frontend.event.*;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.view.GUI.*;
import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.name.Named;
import javafx.application.Application;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.HashMap;

public class MainFx extends Application {

    public static final String APP_TITLE = "MiniGit";

    @Inject
    private MiniGitEventHandler miniGitModel;

    @Inject
    private MenuBarViewFxml menuBarView;

    @Inject
    private ToolBarViewFxml toolBarView;

    @Inject  @Named("commandLine")
    private ControlledFxView commandLineView;

    @Inject
    private CurrentBranchViewFxml currentBranchView;

    @Inject
    private FileManagerViewFxml fileManagerView;

    @Inject
    private CurrentFileViewFxml currentFileView;

    @Inject
    private TextEditorViewFxml textEditorView;

    @Inject
    private UserFeedbackViewFxml userFeedbackView;

    @Inject @Named("preferences")
    private DialogFxView preferencesView;

    @Inject @Named("saveRepositoryAs")
    private DialogFxView saveRepositoryAsView;

    @Inject @Named("help")
    private DialogFxView helpView;

    @Inject @Named("about")
    private DialogFxView aboutView;

    @Inject @Named("fileChooser")
    private DialogFxView fileChooserView;

    @Inject
    private QuitViewFxml quitView;

    @Inject @Named("newFile")
    private DialogFxView newFileView;

    @Inject @Named("unsavedFile")
    private DialogFxView unsavedFileView;

    @Inject @Named("deleteFile")
    private DialogFxView deleteFileView;

    @Inject @Named("newBranch")
    private DialogFxView newBranchView;

    @Inject
    private CommandEventController commandExecutionController;

    @Inject
    private PreferencesEventController preferencesController;

    @Inject
    private RepositoryEventController repositoryController;

    @Inject
    private FileEventController fileController;

    @Inject
    private HelpEventController helpController;

    @Inject
    private AboutEventController aboutController;

    @Inject
    private QuitEventController quitController;

    @Inject
    private BranchEventController branchController;

    final private Command quitCommand;

    public MainFx() {
        this(Guice.createInjector(new GuiDiModule()));
    }

    public MainFx(Injector injector) {
        injector.injectMembers(this);

        HashMap<String, Command> commands = new HashMap<>();

        Command executeUserCommandCommand = new ExecuteVCSCommandCommand(this.commandExecutionController);
        commands.put("executeUserCommandCommand", executeUserCommandCommand);

        Command showHelpCommand = new ShowHelpCommand(this.helpController);
        commands.put("showHelpCommand", showHelpCommand);

        Command showAboutCommand = new ShowAboutCommand(this.aboutController);
        commands.put("showAboutCommand", showAboutCommand);

        Command showPreferencesCommand = new ShowPreferencesCommand(this.preferencesController);
        commands.put("showPreferencesCommand", showPreferencesCommand);

        Command savePreferencesCommand = new SavePreferencesCommand(this.preferencesController);
        commands.put("savePreferencesCommand", savePreferencesCommand);

        Command showSaveRepoAsCommand = new ShowSaveRepoAsCommand(this.repositoryController);
        commands.put("showSaveRepoAsCommand", showSaveRepoAsCommand);

        Command newRepositoryCommand = new AfterPendingEditsCommand(this.fileController,
                new NewRepositoryCommand(this.repositoryController));
        commands.put("newRepositoryCommand", newRepositoryCommand);

        Command saveRepositoryAsCommand = new SaveRepositoryAsCommand(this.repositoryController);
        commands.put("saveRepositoryAsCommand", saveRepositoryAsCommand);

        Command saveRepositoryCommand = new SaveRepositoryCommand(this.repositoryController);
        commands.put("saveRepositoryCommand", saveRepositoryCommand);

        Command openRepositoryCommand = new OpenRepositoryCommand(this.repositoryController);
        commands.put("openRepositoryCommand", openRepositoryCommand);

        Command showOpenRepositoryCommand = new AfterPendingEditsCommand(this.fileController,
                new ShowOpenRepositoryCommand(this.repositoryController));
        commands.put("showOpenRepositoryCommand", showOpenRepositoryCommand);

        Command selectFileCommand = new SelectFileCommand(this.fileController);
        commands.put("selectFileCommand", selectFileCommand);

        Command showNewFileCommand = new ShowNewFileCommand(this.fileController);
        commands.put("showNewFileCommand", showNewFileCommand);

        Command newFileCommand = new NewFileCommand(this.fileController);
        commands.put("newFileCommand", newFileCommand);

        Command editFileCommand = new EditFileCommand(this.fileController);
        commands.put("editFileCommand", editFileCommand);

        Command changeFileContentCommand = new ChangeFileContentCommand(this.fileController);
        commands.put("changeFileContentCommand", changeFileContentCommand);

        Command saveFileCommand = new SaveFileCommand(this.fileController);
        commands.put("saveFileCommand", saveFileCommand);

        Command resetFileCommand = new ResetFileCommand(this.fileController);
        commands.put("resetFileCommand", resetFileCommand);

        Command showDeleteFileCommand = new ShowDeleteFileCommand(this.fileController);
        commands.put("showDeleteFileCommand", showDeleteFileCommand);

        Command deleteFileCommand = new DeleteFileCommand(this.fileController);
        commands.put("deleteFileCommand", deleteFileCommand);

        Command saveFileEditsCommand = new SaveFileEditsCommand(this.fileController);
        commands.put("saveFileEditsCommand", saveFileEditsCommand);

        Command discardFileEditsCommand = new DiscardFileEditsCommand(this.fileController);
        commands.put("discardFileEditsCommand", discardFileEditsCommand);

        this.quitCommand = new AfterPendingEditsCommand(this.fileController, new QuitCommand(this.quitController));
        commands.put("quitCommand", this.quitCommand);

        Command confirmQuitCommand = new ConfirmQuitCommand(this.quitController);
        commands.put("confirmQuitCommand", confirmQuitCommand);

        Command showNewBranchCommand = new ShowNewBranchCommand(this.branchController);
        commands.put("showNewBranchCommand", showNewBranchCommand);

        Command checkoutNewBranchCommand = new CheckoutNewBranchCommand(this.branchController);
        commands.put("checkoutNewBranchCommand", checkoutNewBranchCommand);


        this.menuBarView.initialize(commands, this.miniGitModel);
        this.toolBarView.initialize(commands, this.miniGitModel);
        this.commandLineView.initialize(commands, this.miniGitModel);
        this.fileManagerView.initialize(commands, this.miniGitModel);
        this.textEditorView.initialize(commands, this.miniGitModel);
        this.userFeedbackView.initialize(this.miniGitModel);
        this.preferencesView.initialize(commands, this.miniGitModel);
        this.saveRepositoryAsView.initialize(commands, this.miniGitModel);
        this.helpView.initialize(commands, this.miniGitModel);
        this.aboutView.initialize(commands, this.miniGitModel);
        this.quitView.initialize(commands, this.miniGitModel);
        this.currentBranchView.initialize(this.miniGitModel);
        this.currentFileView.initialize(this.miniGitModel);
        this.fileChooserView.initialize(commands, this.miniGitModel);
        this.newFileView.initialize(commands, this.miniGitModel);
        this.unsavedFileView.initialize(commands, this.miniGitModel);
        this.deleteFileView.initialize(commands, this.miniGitModel);
        this.newBranchView.initialize(commands, this.miniGitModel);

        this.preferencesController.initialize(this.preferencesView);

        this.repositoryController.initialize(this.saveRepositoryAsView, this.fileChooserView);

        this.fileController.initialize(this.newFileView, this.unsavedFileView, this.deleteFileView);

        this.helpController.initialize(this.helpView);
        this.aboutController.initialize(this.aboutView);

        this.quitController.initialize(this.quitView);

        this.branchController.initialize(this.newBranchView);

        this.miniGitModel.addObserver(fileManagerView::onFileEditStateChanged, FileEditStateChangeEvent.class);
        this.miniGitModel.addObserver(fileManagerView::onFileListChanged, FileListChangeEvent.class);
        this.miniGitModel.addObserver(fileManagerView::onFileSelectedChanged, FileSelectedChangeEvent.class);

        this.miniGitModel.addObserver(userFeedbackView::onNewFeedbackMessage, FeedbackAddEvent.class);

        this.miniGitModel.addObserver(currentBranchView::onChangeBranch, RepositoryChangeEvent.class);

        this.miniGitModel.addObserver(currentFileView::onFileEditStateChange, FileEditStateChangeEvent.class);
        this.miniGitModel.addObserver(currentFileView::onFileSelectedChange, FileSelectedChangeEvent.class);

        this.miniGitModel.addObserver(textEditorView::onFileContentChange, FileContentChangeEvent.class);

        this.miniGitModel.addObserver(menuBarView::onRepositoryChange, RepositoryChangeEvent.class);
        this.miniGitModel.addObserver(menuBarView::onFileSelectedChange, FileSelectedChangeEvent.class);
        this.miniGitModel.addObserver(menuBarView::onFileEditStateChange, FileEditStateChangeEvent.class);

        this.miniGitModel.addObserver(toolBarView::onRepositoryChange, RepositoryChangeEvent.class);
        this.miniGitModel.addObserver(toolBarView::onFileSelectedChange, FileSelectedChangeEvent.class);
        this.miniGitModel.addObserver(toolBarView::onFileEditStateChange, FileEditStateChangeEvent.class);

        this.miniGitModel.addObserver(quitView::onQuit, QuitEvent.class);

        // after the FeedbackAddEvent observer is registered, otherwise nobody receives the message
        this.miniGitModel.showPreferencesLoadingFeedback();
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setOnCloseRequest(
                windowEvent -> {
                    windowEvent.consume();

                    this.quitCommand.execute();
                }
        );

        VBox topVBox = new VBox();
        topVBox.getChildren().add(this.menuBarView.getNode());
        topVBox.getChildren().add(this.toolBarView.getNode());
        topVBox.getChildren().add(this.commandLineView.getNode());

        VBox fileManagerVBox = new VBox();
        fileManagerVBox.getChildren().add(this.currentBranchView.getNode());
        fileManagerVBox.getChildren().add(this.fileManagerView.getNode());

        VBox textEditorVBox = new VBox();
        textEditorVBox.getChildren().add(this.currentFileView.getNode());
        textEditorVBox.getChildren().add(this.textEditorView.getNode());
        VBox.setVgrow(this.textEditorView.getNode(), Priority.ALWAYS);

        SplitPane splitPane = new SplitPane();
        splitPane.setOrientation(Orientation.HORIZONTAL);
        splitPane.getItems().addAll(fileManagerVBox, textEditorVBox);

        BorderPane mainBorderPane = new BorderPane();
        mainBorderPane.setTop(topVBox);
        mainBorderPane.setCenter(splitPane);
        mainBorderPane.setBottom(this.userFeedbackView.getNode());

        Scene scene = new Scene(mainBorderPane);

        primaryStage.setTitle(MainFx.APP_TITLE);
        primaryStage.setResizable(false);
        primaryStage.setScene(scene);

        this.preferencesView.initOwner(primaryStage);
        this.saveRepositoryAsView.initOwner(primaryStage);
        this.helpView.initOwner(primaryStage);
        this.aboutView.initOwner(primaryStage);
        this.saveRepositoryAsView.initOwner(primaryStage);
        this.fileChooserView.initOwner(primaryStage);
        this.quitView.initOwner(primaryStage);
        this.newFileView.initOwner(primaryStage);
        this.unsavedFileView.initOwner(primaryStage);
        this.deleteFileView.initOwner(primaryStage);

        primaryStage.toFront();
        primaryStage.show();
    }


    public static void main(String[] args) {
        Application.launch(args);
    }

}
