package ch.supsi.minigit.frontend;

import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.CLI.CliMenuCommand;
import com.google.inject.Guice;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class MainCliTest {

    private final InputStream systemIn = System.in;

    private final PrintStream systemOut = System.out;

    // a valid preferences file, so the CLI starts with "Preferences loaded correctly" also from an empty test home
    @BeforeEach
    void createValidPreferencesFile() throws IOException {
        Path preferencesFile = Path.of(System.getProperty("user.home"), ".minigit", "preferences.properties");
        if (Files.notExists(preferencesFile)) {
            Files.createDirectories(preferencesFile.getParent());
            Files.writeString(preferencesFile, "language=en-US\npersistence=filesystem\n", StandardCharsets.UTF_8);
        }
    }

    @AfterEach
    void restoreSystemStreams() {
        System.setIn(this.systemIn);
        System.setOut(this.systemOut);
    }

    private String run(String... lines) {
        String typed = Arrays.stream(lines).map(line -> line + "\n").reduce("", String::concat);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(typed.getBytes(StandardCharsets.UTF_8)));
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

        MainCli.main(new String[0]);

        System.setOut(this.systemOut);
        return output.toString(StandardCharsets.UTF_8);
    }

    private static String start() {
        StringBuilder start = new StringBuilder(translate("preferences.load.correctly")).append(System.lineSeparator())
                .append(translate("cli.welcome")).append(System.lineSeparator());
        int width = Arrays.stream(CliMenuCommand.values()).mapToInt(command -> command.getKey().length()).max().orElse(0);
        for (CliMenuCommand command : CliMenuCommand.values()) {
            start.append(String.format("%-" + width + "s", command.getKey())).append(" -> ")
                    .append(translate(command.getDescriptionKey())).append(System.lineSeparator());
        }

        return start.append(translate("cli.helpHint")).append(System.lineSeparator())
                .append(System.lineSeparator()).toString();
    }

    private static String session(String... commandOutputs) {
        StringBuilder session = new StringBuilder(start());
        for (String commandOutput : commandOutputs) {
            session.append("minigit> ").append(commandOutput).append(System.lineSeparator()).append(System.lineSeparator());
        }

        return session.append("minigit> ").append(System.lineSeparator()).toString();
    }

    private static MiniGitModel model() {
        return Guice.createInjector(new MainDiModule()).getInstance(MiniGitModel.class);
    }

    private static String translate(String key, Object... arguments) {
        return model().translate(key, arguments);
    }

    private static String preferencesQuestions() {
        MiniGitModel model = model();

        return question("preferences.question.language", model.getSupportedLanguages(), model.getLanguage())
                + question("preferences.question.persistence", model.getSupportedPersistences(), model.getPersistence());
    }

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
    void theFullNamesOfTheMenuAreNotCommands() {
        String output = run("about", "preferences", "quit");

        assertEquals(session(translate("command.error.notFound", "about"),
                translate("command.error.notFound", "preferences"), translate("command.error.notFound", "quit")), output);
    }

    @Test
    void saveAndSaveAsNeedAnOpenRepository() {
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

    @Test
    void quitWithoutUnsavedChangesEndsTheCliAtOnce() {
    }

    @Test
    void everyRequiredCommandIsKnownByTheCliAndNeedsAnOpenRepository() {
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

    @Test
    void preferencesAsksTheLanguageAndThePersistenceAndNothingKeepsTheCurrentOnes() {
    }

    @Test
    void preferencesAsksAgainAfterAWrongAnswer() {
    }

    @Test
    void aChangedPreferenceIsSavedAndNeedsARestart() {
    }
}
