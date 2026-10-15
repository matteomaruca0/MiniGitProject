package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.application.MiniGitControllerFacade;
import ch.supsi.minigit.backend.application.MiniGitControllerFacadeInterface;
import ch.supsi.minigit.backend.business.interpreter.Client;
import ch.supsi.minigit.backend.business.interpreter.CommandResult;

import java.io.PrintStream;
import java.util.Scanner;

public class MainCli {

    private static final String PROMPT = "minigit> ";

    // ANSI escape codes: moves the cursor to the top left corner and clears the screen
    private static final String CLEAR_SCREEN = "\033[H\033[2J";

    public static void main( String[] args ) {
        run(MiniGitControllerFacade.getInstance(), new Scanner(System.in), System.out);
    }

    // executes the command lines with the same command handler of the GUI, until the end of the input (Ctrl+D)
    static void run(MiniGitControllerFacadeInterface backend, Scanner input, PrintStream output) {
        output.print(PROMPT);

        while (input.hasNextLine()) {
            CommandResult result = backend.executeCommand(input.nextLine(), Client.CLI);
            if (result.clearsOutput()) {
                output.print(CLEAR_SCREEN);
            }
            result.output().forEach(output::println);

            output.print(PROMPT);
        }

        output.println();
    }

}
