package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.serializer.Serializer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class RepositoryFsDataAccess implements RepositoryDataAccessInterface {

    private static final String EXTENSION = ".json";

    protected RepositoryFsDataAccess() {}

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

    @Override
    public Repository load(String repositoryInfo) throws Exception {
        String serialized = Files.readString(toJsonPath(repositoryInfo));
        return Serializer.deserialize(serialized, Repository.class);
    }

    @Override
    public boolean exists(String repositoryInfo) throws Exception {
        return Files.exists(toJsonPath(repositoryInfo));
    }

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

    private static String extractName(Path path) {
        return path.getFileName().toString().replaceFirst("(?i)\\.json$", "");
    }
}
