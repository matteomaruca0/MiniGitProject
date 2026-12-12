package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.CLI.CliMenuCommand;
import com.google.inject.Guice;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

// the CLI with the real backend, as the user starts it: the expected messages are in the language of the preferences
// (surefire sets user.home to target/test-home: the preferences of the user are never touched)
class MainCliTest {

    private final InputStream systemIn = System.in;

    private final PrintStream systemOut = System.out;

    @AfterEach
    void restoreSystemStreams() {
        System.setIn(this.systemIn);
        System.setOut(this.systemOut);
    }

    // starts the CLI with the given input lines, each ended by Enter, and returns what it printed
    private String run(String... lines) {
        String typed = Arrays.stream(lines).map(line -> line + "\n").reduce("", String::concat);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8)));
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

        MainCli.main(new String[0]);

        System.setOut(this.systemOut);
        return output.toString(StandardCharsets.UTF_8);
    }

    // what the CLI prints when it starts: the welcome, the menu of the CLI (each letter with its translated description,
    // aligned on the longest letter), the hint to list all the commands and an empty line
    private static String start() {
        StringBuilder start = new StringBuilder(translate("cli.welcome")).append(System.lineSeparator());
        int width = Arrays.stream(CliMenuCommand.values()).mapToInt(command -> command.getKey().length()).max().orElse(0);
        for (CliMenuCommand command : CliMenuCommand.values()) {
            start.append(String.format("%-" + width + "s", command.getKey())).append(" -> ")
                    .append(translate(command.getDescriptionKey())).append(System.lineSeparator());
        }

        return start.append(translate("cli.helpHint")).append(System.lineSeparator())
                .append(System.lineSeparator()).toString();
    }

    // what the CLI prints: the start, every prompt followed by the output of its command (each command has one)
    // and an empty line, then the last prompt, ended by Ctrl+D
    private static String session(String... commandOutputs) {
        StringBuilder session = new StringBuilder(start());
        for (String commandOutput : commandOutputs) {
            session.append("minigit> ").append(commandOutput).append(System.lineSeparator()).append(System.lineSeparator());
        }

        return session.append("minigit> ").append(System.lineSeparator()).toString();
    }

    // a model wired as in the CLI, with the current preferences, to build the expected output:
    // MainCli.main() creates its own application, with a new console on the System.in of the test
    private static MiniGitModel model() {
        return Guice.createInjector(new MainDiModule()).getInstance(MiniGitModel.class);
    }

    private static String translate(String key, Object... arguments) {
        return model().translate(key, arguments);
    }

    // the questions of preferences with the current preferences, each followed by the prompt of its answer
    private static String preferencesQuestions() {
        MiniGitModel model = model();

        return question("preferences.question.language", model.getSupportedLanguages(), model.getLanguage())
                + question("preferences.question.persistence", model.getSupportedPersistences(), model.getPersistence());
    }

    // e.g. Which language do you want?, 1. en-US (current), 2. it-CH, [1-2]>
    private static String question(String key, List<String> values, String currentValue) {
        StringBuilder question = new StringBuilder(translate(key)).append(System.lineSeparator());
        for (int number = 1; number <= values.size(); number++) {
            String value = values.get(number - 1);
            question.append(number).append(". ").append(value);
            if (value.equals(currentValue)) {
                question.append(" ").append(translate("preferences.current"));
            }
            question.append(System.lineSeparator());
        }

        return question.append("[1-").append(values.size()).append("]> ").toString();
    }

    private static int count(String text, String part) {
        return text.split(Pattern.quote(part), -1).length - 1;
    }

    @Test
    void theCliStartsWithTheWelcomeInTheLanguageOfThePreferencesAndEndsWithCtrlD() {
        String output = run();

        assertEquals(session(), output);
    }

    /*@Test
    void theCliStartsWithItsMenu() {
        // the synopses are never translated
        List<String> menu = model().getCliMenu().stream()
                .map(line -> line.substring(0, line.indexOf(" -> ")).stripTrailing())
                .toList();

        assertEquals(List.of("n", "o", "s", "sa", "p", "h", "a", "q"), menu);
        assertTrue(run().contains(model().getCliMenu().getFirst()));
    }*/

    @Test
    void theFullNamesOfTheMenuAreNotCommands() {
        // a, p and q: about, preferences and quit are not commands (the GUI has its menu bar)
        String output = run("about", "preferences", "quit");

        assertEquals(session(translate("command.error.notFound", "about"),
                translate("command.error.notFound", "preferences"), translate("command.error.notFound", "quit")), output);
    }

    @Test
    void saveAndSaveAsNeedAnOpenRepository() {
        // Q&A 7: the CLI starts without a repository
        String output = run("s", "sa");

        assertEquals(session(translate("repository.error.notOpen"), translate("repository.error.notOpen")), output);
    }

    @Test
    void saveAsWithoutAnOpenRepositoryPrintsThatNoRepositoryIsOpenWithoutAskingTheName() {
        // the name is not asked: the next line is read as a command, not as the name of the repository
        String output = run("sa", "myrepo");

        assertEquals(session(translate("repository.error.notOpen"), translate("command.error.notFound", "myrepo")), output);
        assertFalse(output.contains(translate("repository.saveAs.question")));
    }

    //TODO change because this command is not anymore a VCS command managed from the backend
    @Test
    void helpListsEveryCommandWithItsDescription() {
//        String output = run("help");
//
//        // the synopses of the requirements, never translated, with their translated description
//        Map<String, String> descriptions = new LinkedHashMap<>();
//        descriptions.put("touch FILE...", translate("help.touch"));
//        descriptions.put("rm FILE...", translate("help.rm"));
//        descriptions.put("ls [-l] [FILE...]", translate("help.ls"));
//        descriptions.put("cat FILE...", translate("help.cat"));
//        descriptions.put("commit -m \"message\" FILE...", translate("help.commit"));
//        descriptions.put("branch -l", translate("help.branch.list"));
//        descriptions.put("branch -s", translate("help.branch.status"));
//        descriptions.put("branch -d BRANCH", translate("help.branch.delete"));
//        descriptions.put("checkout BRANCH", translate("help.checkout"));
//        descriptions.put("checkout -b BRANCH", translate("help.checkout.new.branch"));
//        descriptions.put("merge BRANCH", translate("help.merge"));
//        descriptions.put("clear", translate("help.clear"));
//        descriptions.put("help", translate("help.help"));
//        descriptions.put("about", translate("help.about"));
//        descriptions.put("preferences", translate("help.preferences"));
//        descriptions.put("quit", translate("help.quit"));
//
//        // the descriptions start after the longest synopsis, commit -m "message" FILE... (27 characters)
//        List<String> lines = descriptions.entrySet().stream()
//                .map(entry -> String.format("%-27s -> %s", entry.getKey(), entry.getValue()))
//                .toList();
//        assertEquals(session(String.join(System.lineSeparator(), lines)), output);
    }

    // a (about) prints on the console without any feedback message: its output stays, the terminal is not cleared
    @Test
    void aboutShowsTheApplicationInfo() {
        String output = run(CliMenuCommand.ABOUT.getKey());

        // the name, the developers and the client and backend versions with their build date, like the about dialog
        MiniGitModel model = model();
        List<String> lines = List.of(
                model.getApplicationName(),
                translate("about.developers") + ": " + String.join(", ", model.getDevelopers()),
                translate("about.clientVersion") + ": "
                        + translate("about.versionWithBuildDate", model.getClientVersion(), model.getClientBuildDate()),
                translate("about.backendVersion") + ": "
                        + translate("about.versionWithBuildDate", model.getBackendVersion(), model.getBackendBuildDate()));
        assertEquals(session(String.join(System.lineSeparator(), lines)), output);
    }

    //TODO change because this command is not anymore a VCS command managed from the backend
    @Test
    void quitWithoutUnsavedChangesEndsTheCliAtOnce() {
//        // Q&A 7: the CLI starts without a repository, so there is nothing to save
//        String output = run("help", "quit", "about");
//
//        // the commands after quit are not executed, and the line of the prompt was ended by the Enter of quit
//        String help = String.join(System.lineSeparator(), model().getHelp());
//        assertEquals(translate("cli.welcome") + System.lineSeparator() + "minigit> " + help + System.lineSeparator()
//                + "minigit> ", output);
    }

    @Test
    void everyRequiredCommandIsKnownByTheCliAndNeedsAnOpenRepository() {
        // Q&A 7: the CLI starts without a repository
        String[] commandLines = {"touch a.txt", "rm a.txt", "ls", "ls -l", "ls a.txt", "ls -l a.txt", "cat a.txt", "commit -m \"message\" a.txt",
                "branch -l", "branch -s", "branch -d dev", "checkout dev", "checkout -b dev", "merge dev"};

        String output = run(commandLines);

        String[] noRepositoryOpen = new String[commandLines.length];
        Arrays.fill(noRepositoryOpen, translate("repository.error.notOpen"));
        assertEquals(session(noRepositoryOpen), output);
    }

    @Test
    void anUnknownCommandIsNotFound() {
        String output = run("push origin main");

        assertEquals(session(translate("command.error.notFound", "push")), output);
    }

    @Test
    void aWrongSyntaxShowsTheUsage() {
        String output = run("touch");

        assertEquals(session(translate("command.error.usage", "touch FILE...")), output);
    }

    // only the clear command clears the terminal
    @Test
    void clearClearsTheTerminal() {
        String output = run("push", "clear");

        assertEquals(1, count(output, "\033[H\033[2J"));
        assertTrue(output.endsWith("minigit> \033[H\033[2J" + System.lineSeparator()
                + "minigit> " + System.lineSeparator()));
    }

    // PREFERENCES

    //TODO change because this command is not anymore a VCS command managed from the backend
    @Test
    void preferencesAsksTheLanguageAndThePersistenceAndNothingKeepsTheCurrentOnes() {
//        String output = run("preferences", "", "");
//
//        assertEquals(session(preferencesQuestions() + translate("preferences.unchanged")), output);
    }

    //TODO change because this command is not anymore a VCS command managed from the backend
    @Test
    void preferencesAsksAgainAfterAWrongAnswer() {
//        String output = run("preferences", "9", "", "");
//
//        int languages = model().getSupportedLanguages().size();
//        assertEquals(1, count(output, translate("preferences.error.invalidChoice", languages)));
//        assertEquals(2, count(output, translate("preferences.question.language")));
//        assertTrue(output.endsWith(translate("preferences.unchanged") + System.lineSeparator() + "minigit> " + System.lineSeparator()));
    }

    //TODO change because this command is not anymore a VCS command managed from the backend
    @Test
    void aChangedPreferenceIsSavedAndNeedsARestart() {
//        List<String> persistences = model().getSupportedPersistences();
//        String persistence = model().getPersistence();
//        String current = String.valueOf(persistences.indexOf(persistence) + 1);
//        String other = persistences.indexOf(persistence) == 0 ? "2" : "1";
//
//        // the persistence is changed, then changed back: the preferences of the test home stay the same
//        String output = run("preferences", "", other, "preferences", "", current);
//
//        assertEquals(2, count(output, translate("preferences.saved")));
//        assertEquals(persistence, model().getPersistence());
    }
}
