package ch.supsi.minigit.backend.application.interfaces;

import java.util.List;

// the use cases on the persistence of the repositories (user stories 2 and 3), with the persistence of the preferences:
// a location is the path of the file or the name of the repository in the database.
// Repositories cannot be deleted (Q&A 14) or renamed.
public interface RepositoryPersistenceBusinessInterface {

    // the saved repositories the client shows to the user (Q&A 8), none with the file system (the GUI chooses a file)
    List<String> listSavedRepositories();

    // true if a repository is already saved at the location: "save as" asks the user to overwrite it
    boolean repositoryExists(String location);

    // true if the open repository has been opened or saved, so "save" knows where to save it
    boolean isRepositorySaved();

    // opens the saved repository, replacing the open one: it has no unsaved changes
    void open(String location);

    // saves the open repository where it was opened or saved: a repository never saved needs "save as"
    void save();

    // saves the open repository at the location: a repository already saved there is replaced only if overwrite is true
    void saveAs(String location, boolean overwrite);
}
