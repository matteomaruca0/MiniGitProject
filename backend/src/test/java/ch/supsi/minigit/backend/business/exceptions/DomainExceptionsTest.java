package ch.supsi.minigit.backend.business.exceptions;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DomainExceptionsTest {

    private static void assertKeyAndArguments(MiniGitException exception, String expectedKey, Object... expectedArguments) {
        assertEquals(expectedKey, exception.getMessageKey());
        assertArrayEquals(expectedArguments, exception.getMessageArguments());
    }

    @Test
    void exceptionsWithoutArgumentsHaveOnlyTheKey() {
        assertKeyAndArguments(new NoRepositoryOpenException(), "repository.error.notOpen");
        assertKeyAndArguments(new NothingToCommitException(), "commit.error.nothingToCommit");
    }

    @Test
    void fileExceptionsCarryTheFileName() {
        assertKeyAndArguments(new FileNotFoundException("a.txt"), "file.error.notFound", "a.txt");
        assertKeyAndArguments(new FileAlreadyExistsException("a.txt"), "file.error.alreadyExists", "a.txt");
    }

    @Test
    void branchExceptionsCarryTheBranchName() {
        assertKeyAndArguments(new BranchNotFoundException("dev"), "branch.error.notFound", "dev");
        assertKeyAndArguments(new BranchAlreadyExistsException("dev"), "branch.error.alreadyExists", "dev");
        assertKeyAndArguments(new MergeIntoItselfException("dev"), "branch.error.mergeIntoItself", "dev");
        assertKeyAndArguments(new BranchDeleteItselfException("dev"), "branch.error.deleteItself", "dev");
    }

    @Test
    void invalidNameCarriesTheName() {
        assertKeyAndArguments(new InvalidNameException(" "), "name.error.invalid", " ");
    }

    @Test
    void uncommittedChangesListTheFiles() {
        assertKeyAndArguments(new UncommittedChangesException(List.of("a.txt", "b.txt")), "commit.error.uncommittedChanges", "a.txt, b.txt");
    }

    @Test
    void commandNotFoundCarriesTheCommand() {
        assertKeyAndArguments(new CommandNotFoundException("push"), "command.error.notFound", "push");
    }

    @Test
    void commandSyntaxExceptionsCarryTheUsage() {
        assertKeyAndArguments(CommandSyntaxException.unterminatedQuote(), "command.error.unterminatedQuote");
        assertKeyAndArguments(CommandSyntaxException.usage(List.of("merge BRANCH")), "command.error.usage", "merge BRANCH");
        assertKeyAndArguments(CommandSyntaxException.usage(List.of("checkout BRANCH", "checkout -b BRANCH")),
                "command.error.usage", "checkout BRANCH | checkout -b BRANCH");
    }

    @Test
    void persistenceExceptionsCarryTheRepositoryNameAndTheCause() {
        IOException cause = new IOException("disk full");

        PersistenceException saveFailed = PersistenceException.saveFailed("demo", cause);
        PersistenceException loadFailed = PersistenceException.loadFailed("demo", cause);

        assertKeyAndArguments(saveFailed, "persistence.error.save", "demo");
        assertKeyAndArguments(loadFailed, "persistence.error.load", "demo");
        assertSame(cause, saveFailed.getCause());
        assertSame(cause, loadFailed.getCause());
    }
}
