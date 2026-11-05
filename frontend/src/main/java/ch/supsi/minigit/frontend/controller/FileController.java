package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.FileEventHandler;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.DataView;
import ch.supsi.minigit.frontend.view.DialogView;

import java.util.List;

public class FileController implements FileEventController {

    private static FileController myself;

    private final FileEventHandler fileModel;

    private DialogView newFileView;

    private List<DataView> views;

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
    public void initialize(DialogView newFileView, List<DataView> views) {
        this.newFileView = newFileView;
        this.views = views;
    }

    @Override
    public void selectFile(String fileName) {
        this.fileModel.selectFile(fileName);

        // the file actions are enabled only when a file is selected
        this.views.forEach(DataView::update);
    }

    @Override
    public void showNewFileDialog() {
        this.newFileView.show();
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
        boolean wasUnsaved = this.fileModel.getEditedFile().map(this.fileModel::hasUnsavedEdits).orElse(false);

        this.fileModel.changeEditedContent(content);

        // the text editor already shows the content: the views are updated only when the asterisk (*) appears or disappears
        boolean isUnsaved = this.fileModel.getEditedFile().map(this.fileModel::hasUnsavedEdits).orElse(false);
        if (wasUnsaved != isUnsaved) {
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
    public void resetFile() {
        this.fileModel.resetFile();

        // the text editor is read-only again with the saved content, the feedback (or the error) in the feedback area
        this.views.forEach(DataView::update);
    }

}
