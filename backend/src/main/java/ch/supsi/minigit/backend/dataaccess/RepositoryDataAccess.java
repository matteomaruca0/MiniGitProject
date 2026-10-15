package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;


// 3 Tipologie di salvataggio: 1. Save File - 2. Commit - 3. Save Repository

//Salvataggio di un File -> sostituire contentFile con il committedContent e poi svuotare il committedContent
//Salvataggio di un branch -> NON ESISTE
//Salvataggio del Repository -> va a persistere tutto o sul DB o sull'unico file serializzato
public class RepositoryDataAccess implements RepositoryDataAccessInterface {
    private static RepositoryDataAccess myself;

    private final RepositoryDao repositoryDao;
    private final String persistenceMode;

    protected RepositoryDataAccess(){
        this("filesystem");
    }

    public RepositoryDataAccess(String persistenceMode){
        this.persistenceMode = persistenceMode;
        this.repositoryDao = new RepositoryDao();
    }

    public static RepositoryDataAccess getInstance(){
        if (myself == null)
            myself = new RepositoryDataAccess();
        return myself;
    }

    @Override
    public void save(Repository repository) throws Exception {
        if (persistenceMode.equals("database")){
            this.repositoryDao.save(repository);
        } else {
            saveToFile(repository);
        }
    }

    @Override
    public Repository load(String repositoryName) throws Exception {
        return null;
    }

    private void saveToFile(Repository repository){
        //Save to file
    }

    private Repository loadFromFile(String repositoryName){
        return null;
    }
}
