package ch.supsi.minigit.frontend.console;

import com.google.inject.Inject;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Optional;
import java.util.Scanner;

// the console on the standard input and output of the CLI.
// It is bound as a singleton (see CliDiModule) because there must be a single Scanner on System.in: a Scanner reads
// the input ahead in blocks, so a second one (e.g. one per view) would miss the lines already taken by the first.
public class CliConsole implements CliConsoleInterface {

    private final Scanner input;

    private final PrintStream output;

    @Inject
    protected CliConsole() {
        this(System.in, System.out);
    }

    // allows tests to use their own input and output
    protected CliConsole(InputStream input, PrintStream output) {
        this.input = new Scanner(input);
        this.output = output;
    }

    @Override
    public Optional<String> readLine() {
        return this.input.hasNextLine() ? Optional.of(this.input.nextLine()) : Optional.empty();
    }

    @Override
    public void print(String text) {
        // the prompt must be visible before the user types the answer
        this.output.print(text);
        this.output.flush();
    }

    @Override
    public void println(String line) {
        this.output.println(line);
    }

    @Override
    public void println() {
        this.output.println();
    }

}
