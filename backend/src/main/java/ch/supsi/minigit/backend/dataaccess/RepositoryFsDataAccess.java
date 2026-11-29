package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class RepositoryFsDataAccess implements RepositoryDataAccessInterface {

    private static final String EXTENSION = ".json";

    private static RepositoryFsDataAccess myself;

    protected RepositoryFsDataAccess() {}

    public static RepositoryFsDataAccess getInstance(){
        if (myself == null)
            myself = new RepositoryFsDataAccess();

        return myself;
    }

    // the location is the path of the JSON file, the name of the repository is the one of the file
    @Override
    public Repository save(Repository repository, String destination) throws Exception {
        Path path = toJsonPath(destination);

        String oldName = repository.getNameRepo();
        repository.setName(extractName(path));
        try {
            Files.writeString(path, Serializer.serialize(repository));
            return repository;
        } catch (Exception e) {
            repository.setName(oldName);
            throw e;
        }
    }

    // like save and exists, the extension can be left out: the CLI opens with the same name/path it saved with
    @Override
    public Repository load(String repositoryInfo) throws Exception {
        String serialized = Files.readString(toJsonPath(repositoryInfo));
        return Serializer.deserialize(serialized, Repository.class);
    }

    @Override
    public boolean exists(String repositoryInfo) throws Exception {
        return Files.exists(toJsonPath(repositoryInfo));
    }

    // Q&A 8: the user remembers where the repository was saved, the GUI chooses the file with the file chooser
    @Override
    public List<String> listSaved() {
        return List.of();
    }

    private static Path toJsonPath(String destination) {
        Path path = Path.of(destination);
        String fileName = path.getFileName().toString();
        if (!fileName.toLowerCase().endsWith(EXTENSION)) {
            path = path.resolveSibling(fileName + EXTENSION);
        }
        return path;
    }

    //Only in this repo because we pass an info (the path) and we want the name
    private static String extractName(Path path) {
        return path.getFileName().toString().replaceFirst("(?i)\\.json$", "");
    }
}
