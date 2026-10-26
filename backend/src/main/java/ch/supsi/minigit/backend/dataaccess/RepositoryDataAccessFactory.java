package ch.supsi.minigit.backend.dataaccess;

import ch.supsi.minigit.backend.business.interfaces.RepositoryDataAccessInterface;

public class RepositoryDataAccessFactory {
    public static RepositoryDataAccessInterface create(String persistenceMode){
        return switch (persistenceMode){
            case "database" -> new RepositoryDbDataAccess();
            case "filesystem" -> new RepositoryFsDataAccess();
            default -> throw new IllegalArgumentException();
        };
    }
}
