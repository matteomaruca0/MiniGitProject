package ch.supsi.minigit.backend.business.model;

import ch.supsi.minigit.backend.dataaccess.properties.VersionPropertiesDataAccess;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VersionModelTest {

    // the version information of a build, as the data access gives it
    private static VersionModel versionModel(Map<String, String> versionInfo) {
        return new VersionModel(() -> versionInfo);
    }

    @Test
    void theVersionInformationIsTheOneOfTheResource() {
        VersionModel versionModel = versionModel(Map.of(
                "application.name", "MiniGit",
                "application.version", "1.0",
                "application.build.date", "2026-10-27T08:15:07Z",
                "application.developers", "Matteo Maruca, Andrea Pezzolla, Giovanni Davide Russo"));

        assertEquals("MiniGit", versionModel.getApplicationName());
        assertEquals("1.0", versionModel.getVersion());
        assertEquals(Instant.parse("2026-10-27T08:15:07Z"), versionModel.getBuildDate());
        assertEquals(List.of("Matteo Maruca", "Andrea Pezzolla", "Giovanni Davide Russo"), versionModel.getDevelopers());
    }

    @Test
    void aBuildDateWithAnOffsetIsTheSameMoment() {
        VersionModel versionModel = versionModel(Map.of("application.build.date", "2026-09-24T13:43:00+02:00"));

        assertEquals(Instant.parse("2026-09-24T11:43:00Z"), versionModel.getBuildDate());
    }

    @Test
    void aBuildDateThatIsNotIsoIsAnError() {
        VersionModel versionModel = versionModel(Map.of("application.build.date", "24.09.2026 13.43"));

        assertThrows(IllegalStateException.class, versionModel::getBuildDate);
    }

    @Test
    void theDevelopersAreSplitWithoutBlanksAndEmptyNames() {
        VersionModel versionModel = versionModel(Map.of("application.developers", " Matteo Maruca ,, Andrea Pezzolla,"));

        assertEquals(List.of("Matteo Maruca", "Andrea Pezzolla"), versionModel.getDevelopers());
    }

    @Test
    void aMissingOrBlankValueIsAnError() {
        VersionModel versionModel = versionModel(Map.of("application.version", " "));

        assertThrows(IllegalStateException.class, versionModel::getApplicationName);
        assertThrows(IllegalStateException.class, versionModel::getVersion);
        assertThrows(IllegalStateException.class, versionModel::getDevelopers);
    }

    // the values of the resource are filled by Maven when the backend is built
    @Test
    void theResourceOfTheBuildHasEveryValue() {
        VersionModel versionModel = new VersionModel(VersionPropertiesDataAccess.getInstance());

        assertEquals("MiniGit", versionModel.getApplicationName());
        assertFalse(versionModel.getVersion().contains("${"));
        // it would not be parsed if Maven had not filled it
        assertDoesNotThrow(versionModel::getBuildDate);
        assertEquals(List.of("Matteo Maruca", "Andrea Pezzolla", "Giovanni Davide Russo"), versionModel.getDevelopers());
    }
}
