package ch.supsi.minigit.backend.business.exceptions;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class MiniGitExceptionTest {

    // MiniGitException is abstract: it is tested through a minimal domain exception
    private static class DomainException extends MiniGitException {

        DomainException(String messageKey, Object... messageArguments) {
            super(messageKey, messageArguments);
        }

        DomainException(String messageKey, Throwable cause, Object... messageArguments) {
            super(messageKey, cause, messageArguments);
        }
    }

    @Test
    void keyAndArgumentsAreKept() {
        DomainException exception = new DomainException("file.error.notFound", "a.txt", 3);

        assertEquals("file.error.notFound", exception.getMessageKey());
        assertArrayEquals(new Object[]{"a.txt", 3}, exception.getMessageArguments());
        assertNull(exception.getCause());
    }

    @Test
    void keyWithoutArgumentsHasNoArguments() {
        DomainException exception = new DomainException("repository.error.notOpen");

        assertEquals(0, exception.getMessageArguments().length);
        assertEquals("repository.error.notOpen", exception.getMessage());
    }

    @Test
    void nullArgumentsAreTreatedAsNoArguments() {
        DomainException exception = new DomainException("repository.error.notOpen", (Object[]) null);

        assertEquals(0, exception.getMessageArguments().length);
    }

    @Test
    void causeIsKeptWithAndWithoutArguments() {
        IOException cause = new IOException("disk full");

        DomainException withoutArguments = new DomainException("file.error.write", cause);
        DomainException withArguments = new DomainException("file.error.write", cause, "a.txt");

        assertSame(cause, withoutArguments.getCause());
        assertEquals(0, withoutArguments.getMessageArguments().length);
        assertSame(cause, withArguments.getCause());
        assertArrayEquals(new Object[]{"a.txt"}, withArguments.getMessageArguments());
    }

    @Test
    void messageContainsKeyAndArgumentsForLogs() {
        DomainException exception = new DomainException("file.error.notFound", "a.txt");

        assertEquals("file.error.notFound [a.txt]", exception.getMessage());
    }

    @Test
    void argumentsCannotBeChangedFromOutside() {
        Object[] arguments = {"a.txt"};
        DomainException exception = new DomainException("file.error.notFound", arguments);

        arguments[0] = "changed.txt";
        exception.getMessageArguments()[0] = "changed.txt";

        assertArrayEquals(new Object[]{"a.txt"}, exception.getMessageArguments());
    }

    @Test
    void nullKeyIsRejected() {
        assertThrows(NullPointerException.class, () -> new DomainException(null));
    }

    @Test
    void preferencesExceptionIsAMiniGitException() {
        MiniGitException exception = new PreferencesException("preferences.error.fileRead", "preferences.properties");

        assertEquals("preferences.error.fileRead", exception.getMessageKey());
        assertArrayEquals(new Object[]{"preferences.properties"}, exception.getMessageArguments());
    }
}
