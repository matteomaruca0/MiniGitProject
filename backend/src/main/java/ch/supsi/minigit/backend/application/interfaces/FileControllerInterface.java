package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

public interface FileControllerInterface {
    // new empty files in the current branch, with the translated feedback for the user: created, or the message of the error
    String addFiles(String... names);
    // files removed from the current branch, with the translated feedback for the user: deleted, or the message of the error
    String removeFiles(String... names);
    String readContent(String name);
    // the pending edits of the file, which is unsaved until it is saved or reset
    void changeFileContent(String name, String content);
    void resetFileContent(String name);
    // the content of the file saved in the repository state, with the translated feedback for the user: saved, or the message of the error
    String saveFile(String name, String content);
    // the file back to its last saved content, with the translated feedback for the user: reset, or the message of the error
    String resetFile(String name);
}
