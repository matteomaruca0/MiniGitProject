package ch.supsi.minigit.frontend.view;

public class FileChooserFactory {
    public static FileChooserInterface create(String persistenceMode){
        switch (persistenceMode){
            case "database" -> { return new FileChooserFsViewFxml();}
            case "filesystem" -> { return new FileChooserDbViewFxml();}
            default -> { return new FileChooserDbViewFxml(); } //TODO vedere se da cambiare con altro
        }
    }
}