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

}
