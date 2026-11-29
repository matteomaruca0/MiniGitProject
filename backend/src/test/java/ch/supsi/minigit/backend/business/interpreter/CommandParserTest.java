package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exceptions.CommandNotFoundException;
import ch.supsi.minigit.backend.business.exceptions.CommandSyntaxException;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {

    private final CommandParser parser = CommandParser.getInstance();

    // parses a command line that must be valid
    private ParsedCommand parse(String commandLine) {
        return this.parser.parse(commandLine).orElseThrow();
    }

    private void assertUsage(String commandLine, String expectedUsage) {
        CommandSyntaxException exception = assertThrows(CommandSyntaxException.class, () -> this.parser.parse(commandLine), commandLine);

        assertEquals("command.error.usage", exception.getMessageKey());
        assertArrayEquals(new Object[]{expectedUsage}, exception.getMessageArguments(), commandLine);
    }

    // SYNOPSES

    @Test
    void everySynopsisIsParsed() {
        Map<String, CommandSynopsis> examples = new LinkedHashMap<>();
        examples.put("touch a.txt", CommandSynopsis.TOUCH);
        examples.put("rm a.txt", CommandSynopsis.RM);
        examples.put("ls a.txt", CommandSynopsis.LS);
        examples.put("cat a.txt", CommandSynopsis.CAT);
        examples.put("commit -m \"message\" a.txt", CommandSynopsis.COMMIT);
        examples.put("branch -l", CommandSynopsis.BRANCH_LIST);
        examples.put("branch -s", CommandSynopsis.BRANCH_STATUS);
        examples.put("branch -d dev", CommandSynopsis.BRANCH_DELETE);
        examples.put("checkout dev", CommandSynopsis.CHECKOUT);
        examples.put("checkout -b dev", CommandSynopsis.CHECKOUT_NEW_BRANCH);
        examples.put("merge dev", CommandSynopsis.MERGE);
        examples.put("clear", CommandSynopsis.CLEAR);
        examples.put("n", CommandSynopsis.NEW_REPOSITORY);
        examples.put("o", CommandSynopsis.OPEN_REPOSITORY);
        examples.put("s", CommandSynopsis.SAVE_REPOSITORY);
        examples.put("sa", CommandSynopsis.SAVE_REPOSITORY_AS);
        examples.put("p", CommandSynopsis.PREFERENCES);
        examples.put("h", CommandSynopsis.HELP);
        examples.put("a", CommandSynopsis.ABOUT);
        examples.put("q", CommandSynopsis.QUIT);

        // a new synopsis needs an example here
        assertEquals(Set.of(CommandSynopsis.values()), Set.copyOf(examples.values()));
        examples.forEach((commandLine, synopsis) -> assertEquals(synopsis, parse(commandLine).synopsis(), commandLine));
    }

    @Test
    void lsIsParsedInBothClients() {
        // the parser is the same for both clients: refusing a command in a client is up to the execution of the commands
        assertEquals(CommandSynopsis.LS, parse("ls a.txt").synopsis());
    }

    @Test
    void anUnknownCommandIsNotFound() {
        CommandNotFoundException exception = assertThrows(CommandNotFoundException.class, () -> this.parser.parse("push origin main"));

        assertEquals("command.error.notFound", exception.getMessageKey());
        assertArrayEquals(new Object[]{"push"}, exception.getMessageArguments());
    }

    @Test
    void aCommandThatIsNotAvailableIsNotFound() {
        List<CommandSynopsis> withoutLs = List.of(CommandSynopsis.TOUCH, CommandSynopsis.HELP);

        // also with a wrong syntax: its usage is not known
        assertThrows(CommandNotFoundException.class, () -> this.parser.parse("ls a.txt", withoutLs));
        assertThrows(CommandNotFoundException.class, () -> this.parser.parse("ls", withoutLs));
        assertEquals(CommandSynopsis.TOUCH, this.parser.parse("touch a.txt", withoutLs).orElseThrow().synopsis());
    }

    @Test
    void onlyTheAvailableSynopsesOfACommandAreUsed() {
        CommandSyntaxException exception = assertThrows(CommandSyntaxException.class,
                () -> this.parser.parse("checkout -b dev", List.of(CommandSynopsis.CHECKOUT)));

        assertArrayEquals(new Object[]{"checkout BRANCH"}, exception.getMessageArguments());
    }

    @Test
    void commandNamesAreCaseSensitive() {
        assertThrows(CommandNotFoundException.class, () -> this.parser.parse("TOUCH a.txt"));
    }

    @Test
    void aBlankCommandLineIsNoCommand() {
        assertTrue(this.parser.parse("").isEmpty());
        assertTrue(this.parser.parse(" \t  ").isEmpty());
    }

    // SPLITTING

    @Test
    void wordsAreSplitByWhitespace() {
        assertEquals(List.of("a.txt", "b.txt"), parse("  touch   a.txt\tb.txt  ").arguments());
    }

    @Test
    void quotedStringsAreKeptTogether() {
        ParsedCommand command = parse("commit -m \"my message\" a.txt b.txt");

        assertEquals("my message", command.getFlagValue("-m"));
        assertEquals(List.of("a.txt", "b.txt"), command.arguments());
    }

    @Test
    void quotedArgumentsCanContainSpaces() {
        assertEquals(List.of("my file.txt", "b.txt"), parse("touch \"my file.txt\" b.txt").arguments());
    }

    @Test
    void quotesInsideAWordJoinItsParts() {
        assertEquals(List.of("my file.txt"), parse("touch my\" \"file.txt").arguments());
    }

    @Test
    void emptyQuotesAreAnEmptyWord() {
        assertEquals("", parse("commit -m \"\" a.txt").getFlagValue("-m"));
    }

    @Test
    void apostrophesAreNotQuotes() {
        assertEquals("l'indice", parse("commit -m l'indice a.txt").getFlagValue("-m"));
        assertEquals(List.of("l'altro.txt"), parse("touch l'altro.txt").arguments());
    }

    @Test
    void anUnterminatedQuoteIsASyntaxError() {
        CommandSyntaxException exception = assertThrows(CommandSyntaxException.class, () -> this.parser.parse("commit -m \"my message a.txt"));

        assertEquals("command.error.unterminatedQuote", exception.getMessageKey());
        assertEquals(0, exception.getMessageArguments().length);
    }

    // FLAGS

    @Test
    void flagsCanFollowTheArguments() {
        assertTrue(parse("ls a.txt -l").hasFlag("-l"));
        assertEquals("message", parse("commit a.txt -m message").getFlagValue("-m"));
        assertEquals(CommandSynopsis.CHECKOUT_NEW_BRANCH, parse("checkout dev -b").synopsis());
    }

    @Test
    void theValueOfAFlagCanStartWithADash() {
        ParsedCommand command = parse("commit -m -wip a.txt");

        assertEquals("-wip", command.getFlagValue("-m"));
        assertEquals(List.of("a.txt"), command.arguments());
    }

    @Test
    void unknownFlagsAreWrong() {
        assertUsage("touch -l a.txt", "touch FILE...");
        assertUsage("ls -a a.txt", "ls [-l] [FILE...]");
        assertUsage("branch -x", "branch -l | branch -s | branch -d BRANCH");
    }

    @Test
    void repeatedFlagsAreWrong() {
        assertUsage("ls -l -l a.txt", "ls [-l] [FILE...]");
        assertUsage("commit -m one -m two a.txt", "commit -m \"message\" FILE...");
    }

    @Test
    void parsedCommandsCannotBeChanged() {
        ParsedCommand command = parse("ls -l a.txt");

        assertThrows(UnsupportedOperationException.class, () -> command.arguments().add("b.txt"));
        assertThrows(UnsupportedOperationException.class, () -> command.flags().put("-x", ""));
    }

    // FILESYSTEM COMMANDS

    @Test
    void touchAndRmTakeOneOrMoreFiles() {
        assertEquals(List.of("a.txt"), parse("touch a.txt").arguments());
        assertEquals(List.of("a.txt", "b.txt", "c.txt"), parse("rm a.txt b.txt c.txt").arguments());
    }

    @Test
    void touchAndRmWithoutFilesAreWrong() {
        assertUsage("touch", "touch FILE...");
        assertUsage("rm", "rm FILE...");
    }

    @Test
    void lsHasAnOptionalLongFlag() {
        ParsedCommand plain = parse("ls a.txt b.txt");
        ParsedCommand detailed = parse("ls -l a.txt");

        assertFalse(plain.hasFlag("-l"));
        assertEquals(List.of("a.txt", "b.txt"), plain.arguments());
        assertTrue(detailed.hasFlag("-l"));
        assertEquals(List.of("a.txt"), detailed.arguments());
    }

    @Test
    void lsWithoutFilesIsRight() {
        // without files ls lists all of them, like in a terminal
        assertTrue(parse("ls").arguments().isEmpty());
        assertTrue(parse("ls -l").hasFlag("-l"));
    }

    @Test
    void catTakesOneOrMoreFiles() {
        assertEquals(List.of("a.txt", "b.txt"), parse("cat a.txt b.txt").arguments());
        assertUsage("cat", "cat FILE...");
    }

    // VCS COMMANDS

    @Test
    void commitTakesAMessageAndOneOrMoreFiles() {
        ParsedCommand command = parse("commit -m \"first commit\" a.txt b.txt");

        assertEquals(CommandSynopsis.COMMIT, command.synopsis());
        assertEquals("first commit", command.getFlagValue("-m"));
        assertEquals(List.of("a.txt", "b.txt"), command.arguments());
    }

    @Test
    void commitWithoutMessageOrFilesIsWrong() {
        String usage = "commit -m \"message\" FILE...";

        assertUsage("commit", usage);
        assertUsage("commit a.txt", usage);
        assertUsage("commit -m \"message\"", usage);
        assertUsage("commit a.txt -m", usage);
    }

    @Test
    void branchListsShowsTheStatusOrDeletes() {
        ParsedCommand delete = parse("branch -d dev");

        assertEquals(CommandSynopsis.BRANCH_LIST, parse("branch -l").synopsis());
        assertEquals(CommandSynopsis.BRANCH_STATUS, parse("branch -s").synopsis());
        assertEquals(CommandSynopsis.BRANCH_DELETE, delete.synopsis());
        assertEquals(List.of("dev"), delete.arguments());
    }

    @Test
    void branchNeedsExactlyOneOfItsFlags() {
        // the flags do not tell which synopsis the user meant: the usage shows all of them
        String usage = "branch -l | branch -s | branch -d BRANCH";

        assertUsage("branch", usage);
        assertUsage("branch dev", usage);
        assertUsage("branch -l -s", usage);
        assertUsage("branch -l -d dev", usage);
    }

    @Test
    void onlyBranchDeleteTakesABranch() {
        // the flag tells which synopsis the user meant, only the arguments are wrong
        assertUsage("branch -l dev", "branch -l");
        assertUsage("branch -s dev", "branch -s");
        assertUsage("branch -d", "branch -d BRANCH");
        assertUsage("branch -d dev main", "branch -d BRANCH");
    }

    @Test
    void checkoutSwitchesToABranchOrCreatesIt() {
        ParsedCommand switchBranch = parse("checkout dev");
        ParsedCommand newBranch = parse("checkout -b feature");

        assertEquals(CommandSynopsis.CHECKOUT, switchBranch.synopsis());
        assertEquals(List.of("dev"), switchBranch.arguments());
        assertEquals(CommandSynopsis.CHECKOUT_NEW_BRANCH, newBranch.synopsis());
        assertEquals(List.of("feature"), newBranch.arguments());
    }

    @Test
    void checkoutNeedsExactlyOneBranch() {
        assertUsage("checkout", "checkout BRANCH");
        assertUsage("checkout dev main", "checkout BRANCH");
        assertUsage("checkout -b", "checkout -b BRANCH");
        assertUsage("checkout -b dev main", "checkout -b BRANCH");
    }

    @Test
    void checkoutWithAnUnknownFlagShowsBothSynopses() {
        assertUsage("checkout -x dev", "checkout BRANCH | checkout -b BRANCH");
    }

    @Test
    void mergeTakesExactlyOneBranch() {
        assertEquals(List.of("dev"), parse("merge dev").arguments());
        assertUsage("merge", "merge BRANCH");
        assertUsage("merge dev main", "merge BRANCH");
        assertUsage("merge -b dev", "merge BRANCH");
    }

    // GENERAL PURPOSE COMMANDS

    @Test
    void clearHelpAndAboutTakeNothing() {
        assertUsage("clear all", "clear");
        assertUsage("h touch", "h");
        assertUsage("h -l", "h");
        assertUsage("a minigit", "a");
    }

    // PREFERENCES

    @Test
    void preferencesTakesNothing() {
        // the values of the preferences are asked by the client, not given on the command line
        assertUsage("p language it-CH", "p");
        assertUsage("p -l", "p");
    }

    @Test
    void theFullNamesOfTheMenuAreNotCommands() {
        // help, about, preferences and quit: the GUI has its menu bar, the CLI the letters of its menu
        for (String command : List.of("help", "about", "preferences", "quit")) {
            assertThrows(CommandNotFoundException.class, () -> this.parser.parse(command), command);
        }
    }
}
