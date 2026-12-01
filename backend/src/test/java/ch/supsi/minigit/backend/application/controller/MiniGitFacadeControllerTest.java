package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.BackendDiModule;
import ch.supsi.minigit.backend.business.entity.Repository;
import ch.supsi.minigit.backend.business.model.RepositoryModel;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.db.repository.RepositoryDao;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.util.Modules;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MiniGitFacadeControllerTest {

    private JpaManager jpaManager;

    private RepositoryDao repositoryDao;

    // the backend wired as in the application, every test with its own models
    private Injector injector;

    @BeforeEach
    void setUp() {
        // in-memory H2 database, so the test doesn't need the PostgreSQL Docker container
        this.jpaManager = new JpaManager("minigit-test-pu");
        this.repositoryDao = new RepositoryDao(this.jpaManager);
        this.injector = Guice.createInjector(Modules.override(new BackendDiModule())
                .with(binder -> binder.bind(JpaManager.class).toInstance(this.jpaManager)));
    }

    @AfterEach
    void tearDown() {
        this.jpaManager.close();
    }

    @Test
    public void newRepoTest(){
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);
        RepositoryModel rpmodel = this.injector.getInstance(RepositoryModel.class);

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
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);

        miniGitControllerFacade.newRepository();

        // touch "" gets to the check of the file name only if the command handler sees the open repository
        List<String> result = miniGitControllerFacade.executeCommand("touch \"\"");
        assertEquals(List.of(miniGitControllerFacade.translate("name.error.invalid", "")), result);
        assertEquals(Optional.empty(), miniGitControllerFacade.getCurrentRepositoryName());
        assertEquals(Optional.of("main"), miniGitControllerFacade.getCurrentBranchName());
    }

    // the new file dialog of the GUI (user story 9): a file with the same name is an error for the user, not an exception
    @Test
    public void aNewFileIsCreatedOnlyOnceInTheCurrentBranch(){
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);
        miniGitControllerFacade.newRepository();

        assertEquals(miniGitControllerFacade.translate("file.new.created", "a.txt"), miniGitControllerFacade.addFiles("a.txt"));
        assertEquals(miniGitControllerFacade.translate("file.error.alreadyExists", "a.txt"), miniGitControllerFacade.addFiles("a.txt"));
        assertEquals(List.of("a.txt"), miniGitControllerFacade.getCurrentBranchFileNames());
        assertTrue(miniGitControllerFacade.hasUnsavedChanges());
    }

    @Test
    public void noFileIsCreatedWithoutARepository(){
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);

        assertEquals(miniGitControllerFacade.translate("repository.error.notOpen"), miniGitControllerFacade.addFiles("a.txt"));
    }

    // h asks the CLI to show the help, which the facade gives to both clients (the GUI shows it from its menu)
    @Test
    public void theHelpCommandAsksToShowTheHelpOfTheFacade(){
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);

        assertEquals("get.help", miniGitControllerFacade.executeCliCommand("h").getFirst());
        assertEquals("h: command not found", miniGitControllerFacade.executeCommand("h").getFirst());
        assertTrue(miniGitControllerFacade.getHelp().getFirst().startsWith("touch FILE..."));
    }

    @Test
    public void branchListingAndStatusThroughFacade() {
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);
        miniGitControllerFacade.newRepository();

        assertEquals(List.of("* main"), miniGitControllerFacade.listBranches());

        miniGitControllerFacade.addFiles("file1.txt");
        assertEquals(List.of("file1.txt"), miniGitControllerFacade.branchStatus().addedFiles());
    }
}
