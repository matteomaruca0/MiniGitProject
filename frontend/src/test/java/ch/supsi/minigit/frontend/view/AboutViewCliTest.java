package ch.supsi.minigit.frontend.view;

import ch.supsi.minigit.frontend.console.CliConsole;
import ch.supsi.minigit.frontend.model.MiniGitModel;
import ch.supsi.minigit.frontend.view.CLI.AboutViewCli;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AboutViewCliTest {

    private static final Instant CLIENT_BUILD_DATE = Instant.parse("2026-09-24T11:43:00Z");

    private static final Instant BACKEND_BUILD_DATE = Instant.parse("2026-09-20T08:00:00Z");

    // the model is mocked: the view is tested alone
    private MiniGitModel model;

    @BeforeEach
    void setUp() {
        this.model = mock(MiniGitModel.class);
        when(this.model.getApplicationName()).thenReturn("MiniGit");
        when(this.model.getDevelopers()).thenReturn(List.of("Ada", "Linus"));
        when(this.model.getClientVersion()).thenReturn("1.1");
        when(this.model.getClientBuildDate()).thenReturn(CLIENT_BUILD_DATE);
        when(this.model.getBackendVersion()).thenReturn("1.0");
        when(this.model.getBackendBuildDate()).thenReturn(BACKEND_BUILD_DATE);
        when(this.model.translate("about.developers")).thenReturn("Developers");
        when(this.model.translate("about.clientVersion")).thenReturn("Client version");
        when(this.model.translate("about.backendVersion")).thenReturn("Backend version");
        when(this.model.translate("about.versionWithBuildDate", "1.1", CLIENT_BUILD_DATE)).thenReturn("1.1 (client build)");
        when(this.model.translate("about.versionWithBuildDate", "1.0", BACKEND_BUILD_DATE)).thenReturn("1.0 (backend build)");
    }

    // updates and shows the view, like the controller does, and returns what it printed
    private String show() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        // the protected constructor of the console is reached through an anonymous subclass
        AboutViewCli view = new AboutViewCli(new CliConsole(new ByteArrayInputStream(new byte[0]),
                new PrintStream(output, true, StandardCharsets.UTF_8)) {});
        view.initialize(new HashMap<>(), this.model);

        view.update();
        view.show();

        return output.toString(StandardCharsets.UTF_8);
    }

    // the lines printed by println end with the line separator of the system (\r\n on Windows)
    private static String lines(String... lines) {
        return String.join(System.lineSeparator(), lines) + System.lineSeparator();
    }

    @Test
    void theNameIsFollowedByTheDevelopersAndTheVersionsWithTheirBuildDate() {
        assertEquals(lines("MiniGit", "Developers: Ada, Linus", "Client version: 1.1 (client build)",
                "Backend version: 1.0 (backend build)"), show());
    }

}
