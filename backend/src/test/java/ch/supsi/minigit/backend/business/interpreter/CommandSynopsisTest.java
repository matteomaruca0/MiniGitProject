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
                "ls [-l] FILE...",
                "commit -m \"message\" FILE...",
                "branch -l",
                "branch -s",
                "branch -d BRANCH",
                "checkout BRANCH",
                "checkout -b BRANCH",
                "merge BRANCH",
                "clear",
                "help",
                "h",
                "p"
        ), synopses);
    }

    @Test
    void aCommandCanHaveMoreSynopses() {
        assertEquals(List.of(CommandSynopsis.BRANCH_LIST, CommandSynopsis.BRANCH_STATUS, CommandSynopsis.BRANCH_DELETE),
                CommandSynopsis.of("branch"));
        assertEquals(List.of(CommandSynopsis.CHECKOUT, CommandSynopsis.CHECKOUT_NEW_BRANCH), CommandSynopsis.of("checkout"));
    }

    @Test
    void onlyLsHAndPAreForTheCliOnly() {
        // the GUI already provides a file manager, its help is help and its preferences are in a dialog
        List<CommandSynopsis> cliOnly = Arrays.stream(CommandSynopsis.values()).filter(CommandSynopsis::isCliOnly).toList();

        assertEquals(List.of(CommandSynopsis.LS, CommandSynopsis.H, CommandSynopsis.P), cliOnly);
    }

    @Test
    void onlyHelpIsForTheGuiOnly() {
        // the CLI has the shorter h
        List<CommandSynopsis> guiOnly = Arrays.stream(CommandSynopsis.values()).filter(CommandSynopsis::isGuiOnly).toList();

        assertEquals(List.of(CommandSynopsis.HELP), guiOnly);
    }

    @Test
    void theDescriptionOfASynopsisIsNamedAfterIt() {
        assertEquals("help.touch", CommandSynopsis.TOUCH.getDescriptionKey());
        assertEquals("help.checkout.new.branch", CommandSynopsis.CHECKOUT_NEW_BRANCH.getDescriptionKey());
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
