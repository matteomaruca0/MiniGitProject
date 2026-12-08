package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.observer.Observable;
import ch.supsi.minigit.frontend.view.DialogView;
import com.google.inject.Inject;

import java.util.Objects;

public class FileController extends Observable implements FileEventController {

    private final FileEventHandler fileModel;

    private DialogView newFileView;

    private DialogView unsavedFileView;

    private DialogView deleteFileView;

    private Runnable afterPendingEdits;

    @Inject
    protected FileController(FileEventHandler fileModel) {
        this.fileModel = fileModel;
    }

    @Override
    public void initialize(DialogView newFileView, DialogView unsavedFileView, DialogView deleteFileView) {
        this.newFileView = newFileView;
        this.unsavedFileView = unsavedFileView;
        this.deleteFileView = deleteFileView;
    }

    @Override
    public void selectFile(String fileName) {
        if (Objects.equals(fileName, this.fileModel.getEditedFile().orElse(null))) {
            this.fileModel.selectFile(fileName);
        } else {
            this.runAfterPendingEdits(() -> this.fileModel.selectFile(fileName));
        }
    }

    @Override
    public void showNewFileDialog() {
        this.runAfterPendingEdits(this.newFileView::show);
    }

    @Override
    public void createFile(String fileName) {
        this.fileModel.createFile(fileName);

        this.newFileView.close();
    }

    @Override
    public void editFile() {
        this.fileModel.editFile();
    }

    @Override
    public void changeEditedContent(String content) {
        this.fileModel.changeEditedContent(content);
    }

    @Override
    public void saveFile() {
        this.fileModel.saveFile();
    }

    @Override
    public void showDeleteFileDialog() {
        if (this.fileModel.getSelectedFile().isPresent()) {
            this.deleteFileView.show();
        }
    }

    @Override
    public void deleteFile() {
        this.fileModel.deleteFile();

        this.deleteFileView.close();
    }

    @Override
    public void resetFile() {
        this.fileModel.resetFile();
    }

    @Override
    public void runAfterPendingEdits(Runnable action) {
        if (!this.fileModel.hasUnsavedEdits()) {
            action.run();
            return;
        }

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
    }

}
