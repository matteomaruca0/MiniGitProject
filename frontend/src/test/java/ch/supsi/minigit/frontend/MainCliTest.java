package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.controller.CommandExecutionController;
import ch.supsi.minigit.frontend.controller.PreferencesController;
import ch.supsi.minigit.frontend.controller.QuitController;
import ch.supsi.minigit.frontend.controller.RepositoryController;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.AboutViewCli;
import ch.supsi.minigit.frontend.view.HelpViewCli;
import ch.supsi.minigit.frontend.view.OpenRepositoryViewCli;
import ch.supsi.minigit.frontend.view.PreferencesViewCli;
import ch.supsi.minigit.frontend.view.QuitViewCli;
import ch.supsi.minigit.frontend.view.SaveRepositoryAsViewCli;
import ch.supsi.minigit.frontend.view.TerminalViewCli;
import ch.supsi.minigit.frontend.view.UserFeedbackViewCli;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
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

    @BeforeEach
    @AfterEach
    void resetSingletons() throws Exception {
        // every test starts a new CLI, whose console reads the System.in of the test
        BaseFxTest.setSingleton(CliApplication.class, null);
        BaseFxTest.setSingleton(CliConsole.class, null);
        BaseFxTest.setSingleton(TerminalViewCli.class, null);
        BaseFxTest.setSingleton(PreferencesViewCli.class, null);
        BaseFxTest.setSingleton(HelpViewCli.class, null);
        BaseFxTest.setSingleton(AboutViewCli.class, null);
        BaseFxTest.setSingleton(QuitViewCli.class, null);
        BaseFxTest.setSingleton(OpenRepositoryViewCli.class, null);
        BaseFxTest.setSingleton(SaveRepositoryAsViewCli.class, null);
        BaseFxTest.setSingleton(UserFeedbackViewCli.class, null);
        BaseFxTest.setSingleton(CommandExecutionController.class, null);
        BaseFxTest.setSingleton(PreferencesController.class, null);
        BaseFxTest.setSingleton(QuitController.class, null);
        BaseFxTest.setSingleton(RepositoryController.class, null);
        BaseFxTest.setSingleton(MiniGitModel.class, null);
    }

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

    // what the CLI prints when it starts: the welcome, the menu of the CLI and the hint to list all the commands
    private static String start() {
        StringBuilder start = new StringBuilder(translate("cli.welcome")).append(System.lineSeparator());
        MiniGitModel.getInstance().getCliMenu().forEach(line -> start.append(line).append(System.lineSeparator()));

        return start.append(translate("cli.helpHint")).append(System.lineSeparator()).toString();
    }

    // what the CLI prints: the start, every prompt followed by the output of its command (each command has one),
    // then the last prompt, ended by Ctrl+D
    private static String session(String... commandOutputs) {
        StringBuilder session = new StringBuilder(start());
        for (String commandOutput : commandOutputs) {
            session.append("minigit> ").append(commandOutput).append(System.lineSeparator());
        }

        return session.append("minigit> ").append(System.lineSeparator()).toString();
    }

    private static String translate(String key, Object... arguments) {
        return MiniGitModel.getInstance().translate(key, arguments);
    }

    // the questions of preferences with the current preferences, each followed by the prompt of its answer
    private static String preferencesQuestions() {
        MiniGitModel model = MiniGitModel.getInstance();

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

    @Test
    void theCliStartsWithItsMenu() {
        // the synopses are never translated
        List<String> menu = MiniGitModel.getInstance().getCliMenu().stream()
                .map(line -> line.substring(0, line.indexOf(" -> ")).stripTrailing())
                .toList();

        assertEquals(List.of("n", "o", "s", "sa", "p", "h", "a", "q"), menu);
        assertTrue(run().contains(MiniGitModel.getInstance().getCliMenu().getFirst()));
    }

    @Test
    void theFullNamesOfTheMenuAreNotCommands() {
        // h, a, p and q: help, about, preferences and quit are not commands (the GUI has its menu bar)
        String output = run("help", "about", "preferences", "quit");

        assertEquals(session(translate("command.error.notFound", "help"), translate("command.error.notFound", "about"),
                translate("command.error.notFound", "preferences"), translate("command.error.notFound", "quit")), output);
    }

    @Test
    void saveAndSaveAsNeedAnOpenRepository() {
        // Q&A 7: the CLI starts without a repository
        String output = run("s", "sa");

        assertEquals(session(translate("repository.error.notOpen"), translate("repository.error.notOpen")), output);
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

    //TODO change because this command is not anymore a VCS command managed from the backend
    @Test
    void aboutShowsTheApplicationInfo() {
//        String output = run("about");
//
//        // the name, the developers and the client and backend versions with their build date, like the about dialog
//        MiniGitModel model = MiniGitModel.getInstance();
//        List<String> lines = List.of(
//                model.getApplicationName(),
//                translate("about.developers") + ": " + String.join(", ", model.getDevelopers()),
//                translate("about.clientVersion") + ": "
//                        + translate("about.versionWithBuildDate", model.getClientVersion(), model.getClientBuildDate()),
//                translate("about.backendVersion") + ": "
//                        + translate("about.versionWithBuildDate", model.getBackendVersion(), model.getBackendBuildDate()));
//        assertEquals(session(String.join(System.lineSeparator(), lines)), output);
    }

    //TODO change because this command is not anymore a VCS command managed from the backend
    @Test
    void quitWithoutUnsavedChangesEndsTheCliAtOnce() {
//        // Q&A 7: the CLI starts without a repository, so there is nothing to save
//        String output = run("help", "quit", "about");
//
//        // the commands after quit are not executed, and the line of the prompt was ended by the Enter of quit
//        String help = String.join(System.lineSeparator(), MiniGitModel.getInstance().getHelp());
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

    //TODO change because this command is not anymore a VCS command managed from the backend
    @Test
    void clearClearsTheTerminal() {
//        String output = run("push", "clear");
//
//        assertTrue(output.endsWith("minigit> \033[H\033[2Jminigit> " + System.lineSeparator()));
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
//        int languages = MiniGitModel.getInstance().getSupportedLanguages().size();
//        assertEquals(1, count(output, translate("preferences.error.invalidChoice", languages)));
//        assertEquals(2, count(output, translate("preferences.question.language")));
//        assertTrue(output.endsWith(translate("preferences.unchanged") + System.lineSeparator() + "minigit> " + System.lineSeparator()));
    }

    //TODO change because this command is not anymore a VCS command managed from the backend
    @Test
    void aChangedPreferenceIsSavedAndNeedsARestart() {
//        List<String> persistences = MiniGitModel.getInstance().getSupportedPersistences();
//        String persistence = MiniGitModel.getInstance().getPersistence();
//        String current = String.valueOf(persistences.indexOf(persistence) + 1);
//        String other = persistences.indexOf(persistence) == 0 ? "2" : "1";
//
//        // the persistence is changed, then changed back: the preferences of the test home stay the same
//        String output = run("preferences", "", other, "preferences", "", current);
//
//        assertEquals(2, count(output, translate("preferences.saved")));
//        assertEquals(persistence, MiniGitModel.getInstance().getPersistence());
    }
}
