package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.dto.FileContentDTO;
import ch.supsi.minigit.backend.application.interfaces.FileBusinessInterface;
import ch.supsi.minigit.backend.application.interfaces.FileControllerInterface;
import ch.supsi.minigit.backend.application.interfaces.TranslationsBusinessInterface;
import ch.supsi.minigit.backend.business.exceptions.MiniGitException;
import com.google.inject.Inject;

import java.util.List;
import java.util.Optional;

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
    public FeedbackDTO addFiles(String... names) {
        try {
            this.fileService.addFiles(names);
            return new FeedbackDTO(
                    List.of(this.translationsModel.translate("file.new.created", String.join(", ", names))),
                    FeedbackType.INFO);
        } catch (MiniGitException e) {
            // no repository open, an invalid name or a file with the same name: the errors do not reach the frontend
            return new FeedbackDTO(
                    List.of(this.translationsModel.translate(e)),
                    FeedbackType.ERROR);
        }
    }

    @Override
    public FeedbackDTO removeFiles(String... names) {
        try {
            this.fileService.removeFiles(names);
            return new FeedbackDTO(List.of(this.translationsModel.translate("file.deleted", String.join(", ", names))),
                    FeedbackType.INFO);
        } catch (MiniGitException e) {
            // no repository open or a file that is not in the current branch: the errors do not reach the frontend
            return new FeedbackDTO(List.of(this.translationsModel.translate(e)),
                    FeedbackType.ERROR);
        }
    }

    @Override
    public Optional<String> readContent(String name) {
        try {
            return Optional.ofNullable(fileService.readContent(name));
        } catch (MiniGitException e){
            return Optional.empty();
        }
    }

    @Override
    public void changeFileContent(FileContentDTO fileContentDTO) {
        try {
            fileService.changeFileContent(fileContentDTO.fileName(), fileContentDTO.content());
        } catch (MiniGitException e){
            // nothing because is a void method... //TODO vedere
        }
    }

    @Override
    public FeedbackDTO saveFile(FileContentDTO fileContentDTO) {
        try {
            this.fileService.saveFileContent(fileContentDTO.fileName(), fileContentDTO.content());
            return new FeedbackDTO(
                    List.of(this.translationsModel.translate("file.saved", fileContentDTO.fileName())),
                    FeedbackType.INFO);
        } catch (MiniGitException e) {
            // no repository open or a file that is not in the current branch: the errors do not reach the frontend
            return new FeedbackDTO(
                    List.of(this.translationsModel.translate(e)),
                    FeedbackType.ERROR);
        }
    }

    @Override
    public FeedbackDTO resetFile(String name) {
        try {
            this.fileService.resetFileContent(name);
            return new FeedbackDTO(
                    List.of(this.translationsModel.translate("file.reset", name)),
                    FeedbackType.INFO);
        } catch (MiniGitException e) {
            return new FeedbackDTO(
                    List.of(this.translationsModel.translate(e)),
                    FeedbackType.ERROR);
        }
    }
}
