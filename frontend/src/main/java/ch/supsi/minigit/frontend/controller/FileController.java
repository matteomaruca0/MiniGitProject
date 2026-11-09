package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;
import java.util.Objects;

public class FileController implements FileEventController {

    private static FileController myself;

    private final FileEventHandler fileModel;

    private DialogView newFileView;

    private DialogView unsavedFileView;

    private DialogView deleteFileView;

    private List<DataView> views;

    // the action waiting for the pending edits to be saved or discarded, null if none is waiting
    private Runnable afterPendingEdits;

    protected FileController() {
        this.fileModel = MiniGitModel.getInstance();
    }

    public static FileController getInstance() {
        if (myself == null) {
            myself = new FileController();
        }

        return myself;
    }

    @Override
    public void initialize(DialogView newFileView, DialogView unsavedFileView, DialogView deleteFileView, List<DataView> views) {
        this.newFileView = newFileView;
        this.unsavedFileView = unsavedFileView;
        this.deleteFileView = deleteFileView;
        this.views = views;
    }

    @Override
    public void selectFile(String fileName) {
        if (Objects.equals(fileName, this.fileModel.getEditedFile().orElse(null))) {
            this.fileModel.selectFile(fileName);
        } else {
            this.runAfterPendingEdits(() -> this.fileModel.selectFile(fileName));
        }

        // the file actions are enabled only when a file is selected;
        // while the user is asked, the file manager keeps the edited file selected
        this.views.forEach(DataView::update);
    }

    @Override
    public void showNewFileDialog() {
        // the new file is selected once created: the edited file is left first
        this.runAfterPendingEdits(this.newFileView::show);
    }

    @Override
    public void createFile(String fileName) {
        this.fileModel.createFile(fileName);

        this.newFileView.close();

        // the new file appears selected in the file manager, the feedback (or the error) in the feedback area
        this.views.forEach(DataView::update);
    }

    @Override
    public void editFile() {
        this.fileModel.editFile();

        // the text editor becomes editable, save and reset are enabled
        this.views.forEach(DataView::update);
    }

    @Override
    public void changeEditedContent(String content) {
        boolean wasUnsaved = this.fileModel.hasUnsavedEdits();

        this.fileModel.changeEditedContent(content);

        // the text editor already shows the content: the views are updated only when the asterisk (*) appears or disappears
        if (wasUnsaved != this.fileModel.hasUnsavedEdits()) {
            this.views.forEach(DataView::update);
        }
    }

    @Override
    public void saveFile() {
        this.fileModel.saveFile();

        // the text editor is read-only again with the saved content, the feedback (or the error) in the feedback area
        this.views.forEach(DataView::update);
    }

    @Override
    public void showDeleteFileDialog() {
        // the action is enabled only when a file is selected
        if (this.fileModel.getSelectedFile().isPresent()) {
            this.deleteFileView.show();
        }
    }

    @Override
    public void deleteFile() {
        this.fileModel.deleteFile();

        this.deleteFileView.close();

        // the file disappears from the file manager, the editor is cleared, the feedback (or the error) in the feedback area
        this.views.forEach(DataView::update);
    }

    @Override
    public void resetFile() {
        this.fileModel.resetFile();

        // the text editor is read-only again with the saved content, the feedback (or the error) in the feedback area
        this.views.forEach(DataView::update);
    }

    @Override
    public void runAfterPendingEdits(Runnable action) {
        if (!this.fileModel.hasUnsavedEdits()) {
            action.run();
            return;
        }

        // the dialog answers with the save or discard file edits command, or does nothing to go back to the edited file
        this.afterPendingEdits = action;
        this.unsavedFileView.show();
    }

    @Override
    public void saveEditsAndContinue() {
        this.fileModel.saveFile();
        this.continueAfterPendingEdits();
    }

    @Override
    public void discardEditsAndContinue() {
        this.fileModel.resetFile();
        this.continueAfterPendingEdits();
    }

    private void continueAfterPendingEdits() {
        Runnable action = this.afterPendingEdits;
        this.afterPendingEdits = null;

        this.unsavedFileView.close();

        if (action != null) {
            action.run();
        }

        // the feedback of the save or of the reset, and the file or repository the user switched to
        this.views.forEach(DataView::update);
    }

}
