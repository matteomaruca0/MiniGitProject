package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.FileControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.dto.FileItemDTO;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import com.google.inject.Inject;

import java.util.List;

public class FileController implements FileControllerInterface {
    private final FileBusinessInterface fileService;

    private final TranslationsBusinessInterface translationsModel;

    // allows tests to use mocked models
    @Inject
    protected FileController(FileBusinessInterface fileService, TranslationsBusinessInterface translationsModel) {
        this.fileService = fileService;
        this.translationsModel = translationsModel;
    }

    @Override
    public String addFiles(String... names) {
        try {
            this.fileService.addFiles(names);
            return this.translationsModel.translate("file.new.created", String.join(", ", names));
        } catch (MiniGitException e) {
            // no repository open, an invalid name or a file with the same name: the errors do not reach the frontend
            return this.translationsModel.translate(e);
        }
    }

    @Override
    public String removeFiles(String... names) {
        try {
            this.fileService.removeFiles(names);
            return this.translationsModel.translate("file.deleted", String.join(", ", names));
        } catch (MiniGitException e) {
            // no repository open or a file that is not in the current branch: the errors do not reach the frontend
            return this.translationsModel.translate(e);
        }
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
    public void changeFileContent(String name, String content) {
        fileService.changeFileContent(name, content);
    }

    @Override
    public boolean saveFileContent(SaveFileRequest request) { return fileService.saveFileContent(request);}

    @Override
    public void resetFileContent(String name) {
        fileService.resetFileContent(name);
    }

    @Override
    public String saveFile(String name, String content) {
        try {
            this.fileService.saveFileContent(new SaveFileRequest(name, content));
            return this.translationsModel.translate("file.saved", name);
        } catch (MiniGitException e) {
            // no repository open or a file that is not in the current branch: the errors do not reach the frontend
            return this.translationsModel.translate(e);
        }
    }

    @Override
    public String resetFile(String name) {
        try {
            this.fileService.resetFileContent(name);
            return this.translationsModel.translate("file.reset", name);
        } catch (MiniGitException e) {
            return this.translationsModel.translate(e);
        }
    }
}
