package ch.supsi.minigit.backend.application.controller;

import ch.supsi.minigit.backend.application.interfaces.HelpBusinessInterface;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HelpControllerTest {

    @Test
    void theHelpIsTheOneOfTheModel() {
        HelpBusinessInterface helpModel = mock(HelpBusinessInterface.class);
        when(helpModel.getHelp()).thenReturn(List.of("clear -> Clear the output area"));

        assertEquals(List.of("clear -> Clear the output area"), new HelpController(helpModel).getHelp());
    }
}
