package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.view.GUI.SavRepositoryAsDbViewFxml;
import ch.supsi.minigit.frontend.view.GUI.SaveRepositoryAsFsViewFxml;
import ch.supsi.minigit.frontend.view.GUI.SaveRepositoryAsInterface;

public class SaveRepositoryAsFactory {
    public static SaveRepositoryAsInterface create(String persistenceMode){
        switch (persistenceMode){
            case "database" -> { return SavRepositoryAsDbViewFxml.getInstance(); }
            case "filesystem" -> { return SaveRepositoryAsFsViewFxml.getInstance(); }
            default -> { return SavRepositoryAsDbViewFxml.getInstance(); } //TODO vedere se da cambiare con altro
        }
    }
}
