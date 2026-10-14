package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.model.RepositoryModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MiniGitFacadeControllerTest {

    @Test
    public void newRepoTest(){
        MiniGitControllerFacade miniGitControllerFacade = new MiniGitControllerFacade();
        RepositoryModel rpmodel = RepositoryModel.getInstance();

        miniGitControllerFacade.newRepository("minigit");

        assertNotNull(rpmodel.getCurrentRepository());
        assertEquals("minigit", rpmodel.getCurrentRepository().getNameRepo());
        assertEquals("main", rpmodel.getCurrentRepository().getBranches().getFirst().getNameBranch());
    }
}
