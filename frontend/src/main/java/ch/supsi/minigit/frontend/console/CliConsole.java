package ch.supsi.minigit.frontend.console;

import com.google.inject.Inject;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Optional;
import java.util.Scanner;

public class CliConsole implements CliConsoleInterface {

    private final Scanner input;

    private final PrintStream output;

    @Inject
    protected CliConsole() {
        this(System.in, System.out);
    }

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
