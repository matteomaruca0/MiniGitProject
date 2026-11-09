package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.dto.FileItemDTO;
import ch.supsi.minigit.backend.business.dto.SaveFileRequest;

import java.util.List;

// the files of the current branch of the open repository
public interface FileBusinessInterface {

    /**
     * Adds new empty files to the current branch: the repository then has unsaved changes.
     *
     * @throws ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException if no repository is open
     * @throws ch.supsi.minigit.backend.business.exceptions.InvalidNameException if a name is blank or too long
     * (Q&A 12: every artifact has a name)
     * @throws ch.supsi.minigit.backend.business.exceptions.FileAlreadyExistsException if a file has the same name
     */
    void addFiles(String... names);

    /**
     * Removes files from the current branch, e.g. with "Delete file" of the GUI (user story 12):
     * the repository then has unsaved changes.
     *
     * @throws ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException if no repository is open
     * @throws ch.supsi.minigit.backend.business.exceptions.FileNotFoundException if a file is not in the current branch
     */
    void removeFiles(String... names);

    List<FileItemDTO> listFiles(String... names);

    // the last saved content of the file, without the pending edits
    String readContent(String name);

    /**
     * The pending edits of a file (e.g. typed in the text editor of the GUI): the file is unsaved until it is saved or reset,
     * the repository state does not change.
     *
     * @throws ch.supsi.minigit.backend.business.exceptions.NoRepositoryOpenException if no repository is open
     * @throws ch.supsi.minigit.backend.business.exceptions.FileNotFoundException if the file is not in the current branch
     */
    void changeFileContent(String name, String content);

    boolean saveFileContent(SaveFileRequest request);

    void resetFileContent(String name);
}
