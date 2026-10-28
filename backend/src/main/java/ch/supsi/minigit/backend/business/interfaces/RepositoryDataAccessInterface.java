package ch.supsi.minigit.backend.business.interfaces;

import ch.supsi.minigit.backend.business.entity.Repository;

import java.util.List;

// 3 Tipologie di salvataggio: 1. Save File - 2. Commit - 3. Save Repository

//Salvataggio di un File -> sostituire contentFile con il committedContent
//Salvataggio di un branch -> NON ESISTE
//Salvataggio del Repository -> va a persistere tutto o sul DB o sull'unico file serializzato

public interface RepositoryDataAccessInterface {
    Repository save(Repository repository) throws Exception;
    Repository saveAs(Repository repository, String destination) throws Exception;
    Repository load(String repositoryInfo) throws Exception;
    boolean exists(String repositoryInfo) throws Exception;

    //TODO delete
    List<String> listNames() throws Exception;
}
