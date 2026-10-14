package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.FileControllerInterface;
import ch.supsi.minigit.backend.business.entity.File;

public class FileController implements FileControllerInterface {
    private static FileController myself;

    protected FileController(){}

    public static FileController getInstance(){
        if (myself == null)
            myself = new FileController();

        return myself;
    }


}
