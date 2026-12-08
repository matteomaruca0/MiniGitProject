package ch.supsi.minigit.backend.application.interfaces;

import ch.supsi.minigit.backend.business.entity.File;

import java.util.List;

public interface FileBusinessInterface {

    void addFiles(String... names);

    void removeFiles(String... names);

    List<File> listFiles(String... names);

    boolean hasPendingEdits(File file);

    String readContent(String name);

    void changeFileContent(String name, String content);

    boolean saveFileContent(String name, String content);

    void resetFileContent(String name);
}
