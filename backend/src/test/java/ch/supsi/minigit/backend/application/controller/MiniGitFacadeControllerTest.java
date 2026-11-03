package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.CommandAction;
import ch.supsi.minigit.backend.application.interfaces.CommandResultInterface;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MiniGitFacadeControllerTest {

    RepositoryDao repositoryDao = new RepositoryDao();

    // in-memory H2 database, so the test doesn't need the PostgreSQL Docker container
    @BeforeAll
    static void setUpAll() {
        JpaManager.setPersistenceUnitName("minigit-test-pu");
    }

    @BeforeEach
    void setUp() {
        RepositoryModel.getInstance().setCurrentRepository(null);
    }

    @Test
    public void newRepoTest(){
        MiniGitControllerFacade miniGitControllerFacade = new MiniGitControllerFacade();
        RepositoryModel rpmodel = RepositoryModel.getInstance();

        miniGitControllerFacade.newRepository();

        assertNotNull(rpmodel.getCurrentRepository());
        assertNull(rpmodel.getCurrentRepository().getNameRepo());
        assertEquals("main", rpmodel.getCurrentRepository().getBranches().getFirst().getNameBranch());

        //Has to be created not stored
        Optional<Repository> notFound = repositoryDao.findByName("default");
        assertTrue(notFound.isEmpty());
    }

    // the command handler and the repository controller must share the same repository model
    @Test
    public void theCommandsSeeTheRepositoryCreatedThroughTheFacade(){
        MiniGitControllerFacade miniGitControllerFacade = new MiniGitControllerFacade();

        miniGitControllerFacade.newRepository();

        // touch "" gets to the check of the file name only if the command handler sees the open repository
        CommandResultInterface result = miniGitControllerFacade.executeCliCommand("touch \"\"");
        assertEquals(List.of(miniGitControllerFacade.translate("name.error.invalid", "")), result.output());
        assertEquals(Optional.empty(), miniGitControllerFacade.getCurrentRepositoryName());
        assertEquals(Optional.of("main"), miniGitControllerFacade.getCurrentBranchName());
    }

    // help asks both clients to show the help, which the facade gives to both
    @Test
    public void theHelpCommandAsksToShowTheHelpOfTheFacade(){
        MiniGitControllerFacade miniGitControllerFacade = new MiniGitControllerFacade();

        assertEquals(CommandAction.OPEN_HELP, miniGitControllerFacade.executeGuiCommand("help").action());
        assertEquals(CommandAction.OPEN_HELP, miniGitControllerFacade.executeCliCommand("help").action());
        assertTrue(miniGitControllerFacade.getHelp().getFirst().startsWith("touch FILE..."));
    }
}
