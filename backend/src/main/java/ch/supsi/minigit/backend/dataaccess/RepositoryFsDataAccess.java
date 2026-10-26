package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class RepositoryFsDataAccess implements RepositoryDataAccessInterface {

    private static RepositoryFsDataAccess myself;
    private Path filePath;

    protected RepositoryFsDataAccess() {}

    public static RepositoryFsDataAccess getInstance(){
        if (myself == null)
            myself = new RepositoryFsDataAccess();

        return myself;
    }

    @Override
    public boolean save(Repository repository) throws Exception {

        String serialized = Serializer.serialize(repository);

        Files.writeString(filePath, serialized);
        return false;
    }

    @Override
    public Repository load(String repositoryInfo) throws Exception {
        String serialized = Files.readString(Path.of(repositoryInfo));

        return Serializer.deserialize(serialized, Repository.class);
    }

    @Override
    public boolean exists(String repositoryInfo) throws Exception {
        return false;
    }

    @Override
    public List<String> listNames() throws Exception {
        return List.of();
    }

    public void setFilePath(Path filePath) {
        this.filePath = filePath;
    }
}
