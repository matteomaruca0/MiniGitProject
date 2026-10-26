package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.FileControllerInterface;
import ch.supsi.minigit.backend.business.dto.FileItemDTO;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.backend.business.service.FileService;

import java.util.List;

public class FileController implements FileControllerInterface {
    private static FileController myself;
    private final FileService fileService;

    protected FileController() {
        this.fileService = FileService.getInstance();
    }

    public static FileController getInstance(){
        if (myself == null)
            myself = new FileController();

        return myself;
    }

    @Override
    public void addFiles(String... names) {
        fileService.addFiles(names);
    }

    @Override
    public void removeFiles(String... names) {
        fileService.removeFiles(names);
    }

    @Override
    public List<FileItemDTO> listFiles(String... names) {
        return fileService.listFiles(names);
    }

    @Override
    public String readContent(String name) {
        return fileService.readContent(name);
    }

    @Override
    public boolean saveFileContent(SaveFileRequest request) { return fileService.saveFileContent(request);}

    @Override
    public void resetFileContent(String name) {
        fileService.resetFileContent(name);
    }
}
