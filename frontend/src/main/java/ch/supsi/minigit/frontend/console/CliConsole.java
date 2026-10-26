package ch.supsi.minigit.frontend.console;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Optional;
import java.util.Scanner;

// the console on the standard input and output of the CLI.
// It is a singleton because there must be a single Scanner on System.in: a Scanner reads the input ahead in blocks,
// so a second one (e.g. one per view) would miss the lines already taken by the first.
public class CliConsole implements CliConsoleInterface {

    private static CliConsole myself;

    private final Scanner input;

    private final PrintStream output;

    // allows tests to use their own input and output
    protected CliConsole(InputStream input, PrintStream output) {
        this.input = new Scanner(input);
        this.output = output;
    }

    public static CliConsole getInstance() {
        if (myself == null) {
            myself = new CliConsole(System.in, System.out);
        }

        return myself;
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
