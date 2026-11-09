package ch.supsi.minigit.frontend.view;

public class SaveRepositoryAsFactory {
    public static SaveRepositoryAsInterface create(String persistenceMode){
        switch (persistenceMode){
            case "database" -> { return SavRepositoryAsDbViewFxml.getInstance(); }
            case "filesystem" -> { return SaveRepositoryAsFsViewFxml.getInstance(); }
            default -> { return SavRepositoryAsDbViewFxml.getInstance(); } //TODO vedere se da cambiare con altro
        }
    }
}
