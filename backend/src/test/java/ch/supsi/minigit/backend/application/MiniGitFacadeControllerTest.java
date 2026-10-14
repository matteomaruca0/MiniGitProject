package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MiniGitFacadeControllerTest {

    RepositoryDao repositoryDao = new RepositoryDao();

    @Test
    public void newRepoTest(){
        MiniGitControllerFacade miniGitControllerFacade = new MiniGitControllerFacade();
        RepositoryModel rpmodel = RepositoryModel.getInstance();

        miniGitControllerFacade.newRepository("minigit");

        assertNotNull(rpmodel.getCurrentRepository());
        assertEquals("minigit", rpmodel.getCurrentRepository().getNameRepo());
        assertEquals("main", rpmodel.getCurrentRepository().getBranches().getFirst().getNameBranch());

        //Has to be created not stored
        Optional<Repository> notFound = repositoryDao.findByName("minigit");
        assertTrue(notFound.isEmpty());
    }
}
