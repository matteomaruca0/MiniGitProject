package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class RepositoryFsDataAccess implements RepositoryDataAccessInterface {

    private static RepositoryFsDataAccess myself;
    private Path currentPath;

    protected RepositoryFsDataAccess() {}

    public static RepositoryFsDataAccess getInstance(){
        if (myself == null)
            myself = new RepositoryFsDataAccess();

        return myself;
    }

    @Override
    public Repository saveAs(Repository repository, String destination) throws Exception {
        Path path = Path.of(destination);
        String fileName = path.getFileName().toString();
        if (!fileName.toLowerCase().endsWith(".json")) {
            path = path.resolveSibling(fileName + ".json");
        }

        String oldName = repository.getNameRepo();
        Path oldPath = this.currentPath;

        this.currentPath = path;
        repository.setName(extractName(path.toString()));
        try {
            return save(repository);
        } catch (Exception e) {
            this.currentPath = oldPath;
            repository.setName(oldName);
            throw e;
        }
    }

    private String extractName(String destination) {
        String fileName = Path.of(destination).getFileName().toString();
        return fileName.replaceFirst("(?i)\\.json$", "");
    }

    @Override
    public Repository save(Repository repository) throws Exception {
        if (this.currentPath == null)
            throw new IllegalStateException("Nessun file associato: usare prima saveAs");

        String serialized = Serializer.serialize(repository);

        Files.writeString(this.currentPath, serialized);
        return repository;
    }

    @Override
    public Repository load(String repositoryInfo) throws Exception {
        Path currentPath1 = Path.of(repositoryInfo);
        String serialized = Files.readString(currentPath1);

        this.currentPath = currentPath1;

        return Serializer.deserialize(serialized, Repository.class);
    }

    @Override
    public boolean exists(String repositoryInfo) throws Exception {
        return Files.exists(Path.of(repositoryInfo));
    }

    @Override
    public List<String> listNames() throws Exception {
        return List.of();
    }
}
