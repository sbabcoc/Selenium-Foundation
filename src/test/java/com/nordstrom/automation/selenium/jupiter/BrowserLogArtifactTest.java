package com.nordstrom.automation.selenium.jupiter;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.logging.Level;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.UnsupportedCommandException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.Logs;

/**
 * Direct unit tests for {@link BrowserLogArtifact} - same style as {@code PageSourceArtifactTest}.
 */
class BrowserLogArtifactTest {

    private interface MockableDriver extends WebDriver, HasCapabilities { }

    private final BrowserLogArtifact artifact = new BrowserLogArtifact();
    private final MockableDriver driver = mock(MockableDriver.class);
    private final Logs logs = mock(Logs.class);

    private ArtifactTestFixture liveSession() {
        WebDriver.Options options = mock(WebDriver.Options.class);
        when(driver.getCapabilities()).thenReturn(mock(Capabilities.class));
        when(driver.manage()).thenReturn(options);
        when(options.logs()).thenReturn(logs);

        ArtifactTestFixture fixture = new ArtifactTestFixture();
        fixture.setDriver(driver);
        return fixture;
    }

    @Test
    void entriesAreFormattedOnePerLine() {
        ArtifactTestFixture fixture = liveSession();
        when(logs.get(LogType.BROWSER)).thenReturn(new LogEntries(Arrays.asList(
                new LogEntry(Level.SEVERE, 0L, "first"), new LogEntry(Level.WARNING, 1500L, "second"))));

        assertTrue(artifact.canGetArtifact(fixture));
        assertEquals("1970-01-01T00:00:00Z [SEVERE] first\n1970-01-01T00:00:01.500Z [WARNING] second\n",
                new String(artifact.getArtifact(fixture, null), StandardCharsets.UTF_8));
    }

    @Test
    void emptyLogReturnsEmptyArtifact() {
        ArtifactTestFixture fixture = liveSession();
        when(logs.get(LogType.BROWSER)).thenReturn(new LogEntries(Collections.<LogEntry>emptyList()));

        assertArrayEquals(new byte[0], artifact.getArtifact(fixture, null));
    }

    @Test
    void unsupportedDriverReturnsEmptyArtifact() {
        ArtifactTestFixture fixture = liveSession();
        when(logs.get(LogType.BROWSER)).thenThrow(new UnsupportedCommandException("unknown command"));

        assertArrayEquals(new byte[0], artifact.getArtifact(fixture, null));
    }

    @Test
    void deadSessionReturnsEmptyArtifact() {
        when(driver.getCapabilities()).thenThrow(new WebDriverException("session terminated"));

        ArtifactTestFixture fixture = new ArtifactTestFixture();
        fixture.setDriver(driver);

        assertFalse(artifact.canGetArtifact(fixture));
        assertArrayEquals(new byte[0], artifact.getArtifact(fixture, null));
    }

    @Test
    void noDriverPresentReportsUnableToCapture() {
        ArtifactTestFixture fixture = new ArtifactTestFixture();

        assertFalse(artifact.canGetArtifact(fixture));
        assertArrayEquals(new byte[0], artifact.getArtifact(fixture, null));
    }

    @Test
    void artifactExtensionIsLog() {
        assertEquals("log", artifact.getArtifactExtension());
    }
}
