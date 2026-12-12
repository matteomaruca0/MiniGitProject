package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.BackendDiModule;
import ch.supsi.minigit.backend.application.dto.FeedbackDTO;
import ch.supsi.minigit.backend.application.dto.FeedbackType;
import ch.supsi.minigit.backend.application.dto.TranslationsDTO;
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
        FeedbackDTO result = miniGitControllerFacade.executeCommand("touch \"\"");
        assertEquals(List.of(miniGitControllerFacade.translate("name.error.invalid", "")), result.messages());
        assertEquals(Optional.empty(), miniGitControllerFacade.getCurrentRepositoryName());
        assertEquals(Optional.of("main"), miniGitControllerFacade.getCurrentBranchName());
    }

    // the new file dialog of the GUI (user story 9): a file with the same name is an error for the user, not an exception
    @Test
    public void aNewFileIsCreatedOnlyOnceInTheCurrentBranch(){
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);
        miniGitControllerFacade.newRepository();

        assertEquals(new FeedbackDTO(List.of(miniGitControllerFacade.translate("file.new.created", "a.txt")), FeedbackType.INFO),
                miniGitControllerFacade.addFiles("a.txt"));
        assertEquals(new FeedbackDTO(List.of(miniGitControllerFacade.translate("file.error.alreadyExists", "a.txt")), FeedbackType.ERROR),
                miniGitControllerFacade.addFiles("a.txt"));
        assertEquals(List.of("a.txt"), miniGitControllerFacade.getCurrentBranchFileNames());
        assertTrue(miniGitControllerFacade.hasUnsavedChanges());
    }

    @Test
    public void noFileIsCreatedWithoutARepository(){
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);

        assertEquals(new FeedbackDTO(List.of(miniGitControllerFacade.translate("repository.error.notOpen")), FeedbackType.ERROR),
                miniGitControllerFacade.addFiles("a.txt"));
    }

    // the help command gives the same help of the facade (the GUI shows it also from its menu)
    @Test
    public void theHelpCommandGivesTheHelpOfTheFacade(){
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);

        assertEquals(miniGitControllerFacade.getHelp(), miniGitControllerFacade.executeCommand("help").messages());
        assertTrue(miniGitControllerFacade.getHelp().getFirst().startsWith("touch FILE..."));
    }

    @Test
    public void branchListingAndStatusThroughFacade() {
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);
        miniGitControllerFacade.newRepository();

        assertEquals(List.of("* main"), miniGitControllerFacade.listBranches());
        // a new repository has no changes: a message, not an empty output
        assertEquals(List.of(miniGitControllerFacade.translate("branch.status.clean")),
                miniGitControllerFacade.executeCommand("branch -s").messages());

        miniGitControllerFacade.addFiles("file1.txt");
        assertEquals(List.of(miniGitControllerFacade.translate("branch.status.added", "file1.txt")),
                miniGitControllerFacade.executeCommand("branch -s").messages());
    }

    // the clear command reaches the client as an action, never as the text "clear"
    @Test
    public void theClearCommandIsAnActionForTheClient() {
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);

        assertEquals(new FeedbackDTO(List.of(), FeedbackType.CLEAR), miniGitControllerFacade.executeCommand("clear"));
    }

    // the texts of the FXML (%key) come from the translations of the backend
    @Test
    public void theTranslationsHaveTheTextsOfTheBundle() {
        MiniGitControllerFacade miniGitControllerFacade = this.injector.getInstance(MiniGitControllerFacade.class);

        TranslationsDTO translations = miniGitControllerFacade.getTranslations();

        assertEquals(miniGitControllerFacade.getPreferences().language(), translations.language());
        assertEquals(miniGitControllerFacade.translate("action.quit"), translations.messages().get("action.quit"));
    }
}
