package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;

//Just has to save both on filesystem both on DB
public class PersistenceManager {

    // 3 Tipologie di salvataggio: 1. Save File - 2. Commit - 3. Save Repository

    //Salvataggio di un File -> sostituire contentFile con il committedContent e poi svuotare il committedContent
    //Salvataggio di un branch -> NON ESISTE
    //Salvataggio del Repository -> va a persistere tutto o sul DB o sull'unico file serializzato

    private final JpaManager jpaManager;

    public PersistenceManager(JpaManager jpaManager) {
        this.jpaManager = jpaManager;
    }

    public void saveRepo(Repository repository, String persistenceMode){
        if (persistenceMode.equals("database")){
            RepositoryDao repositoryDao = new RepositoryDao(this.jpaManager);

        }
    }

    public Repository getRepo(String name){

        return new Repository();
    }
}
