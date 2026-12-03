package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.command.*;
import ch.supsi.minigit.frontend.controller.*;
import ch.supsi.minigit.frontend.event.*;
import ch.supsi.minigit.frontend.model.MiniGitEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.*;
import ch.supsi.minigit.frontend.view.GUI.*;
import javafx.application.Application;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;

public class MainFx extends Application {

    public static final String APP_TITLE = "MiniGit";

    // the concrete classes appear only where the instances are created (getInstance): then they are used through their interfaces
    final private MiniGitEventHandler miniGitModel;

    //Controlled/UncontrolledFxView
    final private MenuBarViewFxml menuBarView;
    final private ToolBarViewFxml toolBarView;
    final private ControlledFxView commandLineView;
    final private CurrentBranchViewFxml currentBranchView;
    final private FileManagerViewFxml fileManagerView;
    final private CurrentFileViewFxml currentFileView;
    final private TextEditorViewFxml textEditorView;
    final private UserFeedbackViewFxml userFeedbackView;

    //DialogFxView
    final private PreferencesViewFxml preferencesView;
    final private DialogFxView saveRepositoryAsView;
    final private HelpViewFxml helpView;
    final private AboutViewFxml aboutView;
    final private DialogFxView fileChooserView;
    final private QuitViewFxml quitView;
    final private NewFileViewFxml newFileView;
    final private UnsavedFileViewFxml unsavedFileView;
    final private DeleteFileViewFxml deleteFileView;
    final private NewBranchViewFxml newBranchView;

    final private ApplicationEventController applicationController;
    final private CommandEventController commandExecutionController;
    final private PreferencesEventController preferencesController;
    final private RepositoryEventController repositoryController;
    final private FileEventController fileController;
    final private HelpEventController helpController;
    final private AboutEventController aboutController;
    final private QuitEventController quitController;
    final private BranchEventController branchController;

    // the close button of the window does the same as the quit command and the quit menu
    final private Command quitCommand;

    public MainFx() {
        // MODELS
        this.miniGitModel = MiniGitModel.getInstance();

        // VIEWS
        this.menuBarView = MenuBarViewFxml.getInstance();
        this.toolBarView = ToolBarViewFxml.getInstance();
        this.commandLineView = CommandLineViewFxml.getInstance();
        this.currentBranchView = CurrentBranchViewFxml.getInstance();
        this.fileManagerView = FileManagerViewFxml.getInstance();
        this.currentFileView = CurrentFileViewFxml.getInstance();
        this.textEditorView = TextEditorViewFxml.getInstance();
        this.userFeedbackView = UserFeedbackViewFxml.getInstance();
        this.preferencesView = PreferencesViewFxml.getInstance();

        this.helpView = HelpViewFxml.getInstance();
        this.aboutView = AboutViewFxml.getInstance();
        this.quitView = QuitViewFxml.getInstance();
        this.newFileView = NewFileViewFxml.getInstance();
        this.unsavedFileView = UnsavedFileViewFxml.getInstance();
        this.deleteFileView = DeleteFileViewFxml.getInstance();
        this.newBranchView = NewBranchViewFxml.getInstance();

        //creation with the factory pattern (db -> dbView / fs -> fsView)
        this.fileChooserView = FileChooserFactory.create(miniGitModel.getPersistence());
        this.saveRepositoryAsView = SaveRepositoryAsFactory.create(miniGitModel.getPersistence());

        // CONTROLLERS
        this.applicationController = ApplicationController.getInstance();
        this.commandExecutionController = CommandExecutionController.getInstance();
        this.preferencesController = PreferencesController.getInstance();
        this.repositoryController = RepositoryController.getInstance();
        this.fileController = FileController.getInstance();
        this.helpController = HelpController.getInstance();
        this.aboutController = AboutController.getInstance();
        this.quitController = QuitController.getInstance();
        this.branchController = BranchController.getInstance();

        // COMMANDS
        HashMap<String, Command> commands = new HashMap<>();

        Command executeUserCommandCommand = new ExecuteUserCommandCommand(this.commandExecutionController);
        commands.put("executeUserCommandCommand", executeUserCommandCommand);

        // help and about: from the menu or from the command line
        Command showHelpCommand = new ShowHelpCommand(this.helpController);
        commands.put("showHelpCommand", showHelpCommand);

        Command showAboutCommand = new ShowAboutCommand(this.aboutController);
        commands.put("showAboutCommand", showAboutCommand);

        Command showPreferencesCommand = new ShowPreferencesCommand(this.preferencesController);
        commands.put("showPreferencesCommand", showPreferencesCommand);

        Command savePreferencesCommand = new SavePreferencesCommand(this.preferencesController);
        commands.put("savePreferencesCommand", savePreferencesCommand);

        //Show the dialog
        Command showSaveRepoAsCommand = new ShowSaveRepoAsCommand(this.repositoryController);
        commands.put("showSaveRepoAsCommand", showSaveRepoAsCommand);

        //Create the repo
        // the pending edits of the edited file are saved or discarded before leaving the repository
        Command newRepositoryCommand = new AfterPendingEditsCommand(this.fileController,
                new NewRepositoryCommand(this.repositoryController));
        commands.put("newRepositoryCommand", newRepositoryCommand);

        //Save the repository with name
        Command saveRepositoryAsCommand = new SaveRepositoryAsCommand(this.repositoryController);
        commands.put("saveRepositoryAsCommand", saveRepositoryAsCommand);

        //Save the current repo
        Command saveRepositoryCommand = new SaveRepositoryCommand(this.repositoryController);
        commands.put("saveRepositoryCommand", saveRepositoryCommand);

        //Commands for the filechooser
        Command openRepositoryCommand = new OpenRepositoryCommand(this.repositoryController);
        commands.put("openRepositoryCommand", openRepositoryCommand);

        Command showOpenRepositoryCommand = new AfterPendingEditsCommand(this.fileController,
                new ShowOpenRepositoryCommand(this.repositoryController));
        commands.put("showOpenRepositoryCommand", showOpenRepositoryCommand);

        // the file selected in the file manager, on which the file actions work
        Command selectFileCommand = new SelectFileCommand(this.fileController);
        commands.put("selectFileCommand", selectFileCommand);

        // new file: from the edit menu or from the tool bar, the dialog asks its name
        Command showNewFileCommand = new ShowNewFileCommand(this.fileController);
        commands.put("showNewFileCommand", showNewFileCommand);

        Command newFileCommand = new NewFileCommand(this.fileController);
        commands.put("newFileCommand", newFileCommand);

        // edit and save file: from the edit menu, from the tool bar or from the file manager
        Command editFileCommand = new EditFileCommand(this.fileController);
        commands.put("editFileCommand", editFileCommand);

        Command changeFileContentCommand = new ChangeFileContentCommand(this.fileController);
        commands.put("changeFileContentCommand", changeFileContentCommand);

        Command saveFileCommand = new SaveFileCommand(this.fileController);
        commands.put("saveFileCommand", saveFileCommand);

        // reset file: the pending edits are discarded
        Command resetFileCommand = new ResetFileCommand(this.fileController);
        commands.put("resetFileCommand", resetFileCommand);

        // delete file: from the edit menu, from the tool bar or from the file manager, the dialog asks to confirm first
        Command showDeleteFileCommand = new ShowDeleteFileCommand(this.fileController);
        commands.put("showDeleteFileCommand", showDeleteFileCommand);

        Command deleteFileCommand = new DeleteFileCommand(this.fileController);
        commands.put("deleteFileCommand", deleteFileCommand);

        // the answers of the dialog shown when leaving the edited file with unsaved edits
        Command saveFileEditsCommand = new SaveFileEditsCommand(this.fileController);
        commands.put("saveFileEditsCommand", saveFileEditsCommand);

        Command discardFileEditsCommand = new DiscardFileEditsCommand(this.fileController);
        commands.put("discardFileEditsCommand", discardFileEditsCommand);

        // quit: from the menu, from the command line or from the close button of the window,
        // once the pending edits of the edited file are saved or discarded
        this.quitCommand = new AfterPendingEditsCommand(this.fileController, new QuitCommand(this.quitController));
        commands.put("quitCommand", this.quitCommand);

        Command confirmQuitCommand = new ConfirmQuitCommand(this.quitController);
        commands.put("confirmQuitCommand", confirmQuitCommand);

        //Show the newBranch dialog
        Command showNewBranchCommand = new ShowNewBranchCommand(this.branchController);
        commands.put("showNewBranchCommand", showNewBranchCommand);

        //Checkout new Branch
        Command checkoutNewBranchCommand = new CheckoutNewBranchCommand(this.branchController);
        commands.put("checkoutNewBranchCommand", checkoutNewBranchCommand);


        // SCAFFOLDING of M-V-C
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

        this.applicationController.initialize(List.of(
                this.menuBarView,
                this.commandLineView,
                this.fileManagerView,
                this.userFeedbackView
        ));

        // the commands change the files and the branch too (touch, rm, checkout)
        this.commandExecutionController.initialize(List.of(
                this.menuBarView,
                this.toolBarView,
                this.commandLineView,
                this.currentBranchView,
                this.fileManagerView,
                this.currentFileView,
                this.textEditorView,
                this.userFeedbackView
        ));

        this.preferencesController.initialize(this.preferencesView, List.of(
                this.userFeedbackView
        ));

        // the actions of the menu, of the tool bar and the command line are enabled once a repository is open
        this.repositoryController.initialize(this.saveRepositoryAsView, this.fileChooserView, List.of(
                this.menuBarView,
                this.userFeedbackView,
                this.toolBarView,
                this.commandLineView,
                this.currentBranchView,
                this.fileManagerView,
                this.currentFileView,
                this.textEditorView
        ));

        // the file actions of the menu, of the tool bar and of the file manager work on the selected file,
        // a new file is selected in the file manager with its feedback in the feedback area,
        // the selected file is shown by the text editor, its pending edits are saved or discarded before leaving it
        this.fileController.initialize(this.newFileView, this.unsavedFileView, this.deleteFileView);

        this.helpController.initialize(this.helpView);
        this.aboutController.initialize(this.aboutView);

        // the quit view also closes the main window when the application quits
        this.quitController.initialize(this.quitView, List.of(
                this.quitView
        ));

        this.branchController.initialize(this.newBranchView, List.of(
                this.menuBarView,
                this.toolBarView,
                this.currentBranchView,
                this.userFeedbackView
        ));

        //Observer bind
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
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // the close button of the window: the quit controller asks the user first if there are unsaved changes
        primaryStage.setOnCloseRequest(
                windowEvent -> {
                    // consume the window event (the main window would be closed otherwise no matter what)
                    windowEvent.consume();

                    this.quitCommand.execute();
                }
        );

        // MENU, TOOL, and COMMAND BARS
        VBox topVBox = new VBox();
        topVBox.getChildren().add(this.menuBarView.getNode());
        topVBox.getChildren().add(this.toolBarView.getNode());
        topVBox.getChildren().add(this.commandLineView.getNode());

        // FILE MANAGER
        VBox fileManagerVBox = new VBox();
        fileManagerVBox.getChildren().add(this.currentBranchView.getNode());
        fileManagerVBox.getChildren().add(this.fileManagerView.getNode());

        // TEXT EDITOR
        VBox textEditorVBox = new VBox();
        textEditorVBox.getChildren().add(this.currentFileView.getNode());
        textEditorVBox.getChildren().add(this.textEditorView.getNode());
        VBox.setVgrow(this.textEditorView.getNode(), Priority.ALWAYS);

        // CENTER PANE
        SplitPane splitPane = new SplitPane();
        splitPane.setOrientation(Orientation.HORIZONTAL);
        splitPane.getItems().addAll(fileManagerVBox, textEditorVBox);

        // MAIN PANE
        BorderPane mainBorderPane = new BorderPane();
        mainBorderPane.setTop(topVBox);
        mainBorderPane.setCenter(splitPane);
        mainBorderPane.setBottom(this.userFeedbackView.getNode());

        // SCENE
        Scene scene = new Scene(mainBorderPane);

        // PRIMARY STAGE
        primaryStage.setTitle(MainFx.APP_TITLE);
        primaryStage.setResizable(false);
        primaryStage.setScene(scene);

        // DIALOGS are shown over the main window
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
