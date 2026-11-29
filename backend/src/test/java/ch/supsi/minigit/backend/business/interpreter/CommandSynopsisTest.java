package ch.supsi.minigit.backend.business.interpreter;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandSynopsisTest {

    @Test
    void theSynopsesAreTheOnesOfTheRequirements() {
        List<String> synopses = Arrays.stream(CommandSynopsis.values()).map(CommandSynopsis::toString).toList();

        assertEquals(List.of(
                "touch FILE...",
                "rm FILE...",
                "ls [-l] [FILE...]",
                "cat FILE...",
                "commit -m \"message\" FILE...",
                "branch -l",
                "branch -s",
                "branch -d BRANCH",
                "checkout BRANCH",
                "checkout -b BRANCH",
                "merge BRANCH",
                "clear",
                "n",
                "o",
                "s",
                "sa",
                "p",
                "h",
                "a",
                "q"
        ), synopses);
    }

    @Test
    void aCommandCanHaveMoreSynopses() {
        assertEquals(List.of(CommandSynopsis.BRANCH_LIST, CommandSynopsis.BRANCH_STATUS, CommandSynopsis.BRANCH_DELETE),
                CommandSynopsis.of("branch"));
        assertEquals(List.of(CommandSynopsis.CHECKOUT, CommandSynopsis.CHECKOUT_NEW_BRANCH), CommandSynopsis.of("checkout"));
    }

    @Test
    void onlyTheMenuOfTheCliIsForTheCliOnly() {
        // the requirements leave ls to the CLI, but the GUI command line offers it too
        List<String> cliOnly = Arrays.stream(CommandSynopsis.values())
                .filter(CommandSynopsis::isCliOnly)
                .map(CommandSynopsis::toString)
                .toList();

        assertEquals(List.of("n", "o", "s", "sa", "p", "h", "a", "q"), cliOnly);
        assertFalse(CommandSynopsis.LS.isCliOnly());
    }

    @Test
    void theDescriptionOfASynopsisIsNamedAfterIt() {
        assertEquals("help.touch", CommandSynopsis.TOUCH.getDescriptionKey());
        assertEquals("help.checkout.new.branch", CommandSynopsis.CHECKOUT_NEW_BRANCH.getDescriptionKey());
        assertEquals("help.preferences", CommandSynopsis.PREFERENCES.getDescriptionKey());
        assertEquals("help.save.repository.as", CommandSynopsis.SAVE_REPOSITORY_AS.getDescriptionKey());
    }

    @Test
    void anUnknownCommandHasNoSynopses() {
        assertTrue(CommandSynopsis.of("push").isEmpty());
    }

    @Test
    void variadicArgumentsAreOneOrMore() {
        assertFalse(CommandSynopsis.TOUCH.acceptsArguments(0));
        assertTrue(CommandSynopsis.TOUCH.acceptsArguments(1));
        assertTrue(CommandSynopsis.TOUCH.acceptsArguments(3));
    }

    @Test
    void aSingleArgumentIsExactlyOne() {
        assertFalse(CommandSynopsis.MERGE.acceptsArguments(0));
        assertTrue(CommandSynopsis.MERGE.acceptsArguments(1));
        assertFalse(CommandSynopsis.MERGE.acceptsArguments(2));
    }

    @Test
    void aCommandWithoutArgumentsAcceptsNone() {
        assertTrue(CommandSynopsis.HELP.acceptsArguments(0));
        assertFalse(CommandSynopsis.HELP.acceptsArguments(1));
    }

    @Test
    void flagsAreFoundByName() {
        CommandSynopsis.Flag message = CommandSynopsis.COMMIT.getFlag("-m").orElseThrow();

        assertTrue(message.required());
        assertTrue(message.hasValue());
        assertFalse(CommandSynopsis.LS.getFlag("-l").orElseThrow().required());
        assertTrue(CommandSynopsis.COMMIT.getFlag("-l").isEmpty());
    }
}
