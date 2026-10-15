package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;

import java.util.List;
import java.util.Optional;


// 3 Tipologie di salvataggio: 1. Save File - 2. Commit - 3. Save Repository

//Salvataggio di un File -> sostituire contentFile con il committedContent e poi svuotare il committedContent
//Salvataggio di un branch -> NON ESISTE
//Salvataggio del Repository -> va a persistere tutto o sul DB o sull'unico file serializzato
public class RepositoryDataAccess implements RepositoryDataAccessInterface {
    private static RepositoryDataAccess myself;

    private final RepositoryDao repositoryDao;

    protected RepositoryDataAccess(){
        this.repositoryDao = new RepositoryDao();
    }

    public static RepositoryDataAccess getInstance(){
        if (myself == null)
            myself = new RepositoryDataAccess();
        return myself;
    }

    @Override
    public void save(Repository repository, String persistenceMode) throws Exception {
        if (persistenceMode.equals("database")){
            this.repositoryDao.save(repository);
        } else {
            saveToFile(repository);
        }
    }

    @Override
    public Repository load(String repositoryName, String persistenceMode) throws Exception {
        if (persistenceMode.equals("database")){
            return repositoryDao.findByName(repositoryName).orElseThrow();
        } else {
            return loadFromFile(repositoryName);
        }
    }

    @Override
    public boolean exists(String repositoryName, String persistenceMode) throws Exception {
        if (persistenceMode.equals("database")){
            return repositoryDao.findByName(repositoryName).isPresent();
        } else {
            return existsFromFilesystem(repositoryName);
        }
    }

    @Override
    public List<String> listNames(String persistenceMode) throws Exception {
        if (persistenceMode.equals("database")){
            return repositoryDao.findAll().stream()
                    .map(Repository::getNameRepo)
                    .toList();
        } else {
            return listNamesFromFilesystem();
        }
    }

    private void saveToFile(Repository repository) throws Exception{
        //Save to file
    }

    private Repository loadFromFile(String repositoryName) throws Exception{
        return null;
    }

    private boolean existsFromFilesystem(String repositoryName) throws Exception{
        return false;
    }

    private List<String> listNamesFromFilesystem() throws Exception{
        return List.of();
    }
}
